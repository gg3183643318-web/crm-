package com.company.crm.customer;

import com.company.crm.common.exception.BadRequestException;
import com.company.crm.common.exception.ResourceNotFoundException;
import com.company.crm.common.id.IdGenerator;
import java.util.ArrayList;
import java.util.Comparator;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private static final DateTimeFormatter MINUTE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final long DEFAULT_CREATOR_ID = 1L;
    private static final int MAX_TITLE_LENGTH = 200;

    private final DemoCustomerRepository customerRepository;
    private final CustomerReadRepository customerReadRepository;
    private final ActivityRecordRepository activityRecordRepository;
    private final IdGenerator idGenerator;

    public CustomerService(
        CustomerReadRepository customerReadRepository,
        DemoCustomerRepository customerRepository,
        ActivityRecordRepository activityRecordRepository,
        IdGenerator idGenerator
    ) {
        this.customerReadRepository = customerReadRepository;
        this.customerRepository = customerRepository;
        this.activityRecordRepository = activityRecordRepository;
        this.idGenerator = idGenerator;
    }

    public List<CustomerTreeNodeDto> getCustomerTree() {
        List<CustomerDto> customers = customerReadRepository.findAll();
        Map<Long, List<CustomerDto>> childrenByParentId = customers.stream()
            .filter(customer -> customer.parentCustomerId() != null)
            .collect(Collectors.groupingBy(CustomerDto::parentCustomerId));

        return customers.stream()
            .filter(customer -> customer.parentCustomerId() == null)
            .sorted(Comparator.comparingLong(CustomerDto::id))
            .map(root -> toTreeNode(root, childrenByParentId))
            .toList();
    }

    public CustomerDto getCustomer(long id) {
        return customerReadRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("客户不存在: " + id));
    }

    public List<ContactDto> getContacts(long customerId) {
        getCustomer(customerId);
        return customerReadRepository.findContactsByCustomerId(customerId);
    }

    public List<ActivityRecordDto> getActivityRecords(long customerId) {
        getCustomer(customerId);
        return customerReadRepository.findActivityRecordsByCustomerId(customerId);
    }

    @Transactional
    public ActivityRecordDto createActivityRecord(long customerId, ActivityRecordCreateRequest request) {
        getCustomer(customerId);
        ActivityRecordCreateRequest safeRequest = request == null
            ? new ActivityRecordCreateRequest(null, List.of(), null, null, null, null, null, null, null, null, null, null, null, null)
            : request;

        if (safeRequest.customerId() != null && safeRequest.customerId() != customerId) {
            throw new BadRequestException("请求体 customerId 与路径不一致");
        }

        String activityType = trimToNull(safeRequest.activityType());
        if (activityType == null) {
            throw new BadRequestException("活动类型不能为空");
        }
        if (!activityRecordRepository.isEnabledActivityType(activityType)) {
            throw new BadRequestException("活动类型无效: " + activityType);
        }

        LocalDateTime activityTime = parseRequiredDateTime(safeRequest.activityTime(), "活动时间");
        LocalDateTime nextFollowTime = parseOptionalDateTime(safeRequest.nextFollowTime(), "下次跟进时间");

        String title = trimToNull(safeRequest.title());
        String content = trimToNull(safeRequest.content());
        if (title == null && content == null) {
            throw new BadRequestException("标题或内容至少填写一个");
        }
        String normalizedTitle = title == null ? deriveTitleFromContent(content) : title;
        String normalizedContent = content == null ? title : content;

        List<Long> contactIds = normalizeIds(safeRequest.contactIds());
        validateContactsBelongToCustomer(customerId, contactIds);

        Long opportunityId = safeRequest.opportunityId();
        if (opportunityId != null && !activityRecordRepository.opportunityBelongsToCustomer(customerId, opportunityId)) {
            throw new BadRequestException("销售机会不属于当前客户: " + opportunityId);
        }

        Long taskId = safeRequest.taskId();
        if (taskId != null && !activityRecordRepository.taskBelongsToCustomer(customerId, taskId)) {
            throw new BadRequestException("任务不属于当前客户: " + taskId);
        }

        long creatorId = safeRequest.creatorId() == null ? DEFAULT_CREATOR_ID : safeRequest.creatorId();
        if (!activityRecordRepository.userExists(creatorId)) {
            throw new BadRequestException("创建人不存在: " + creatorId);
        }

        ActivityRecordInsertCommand command = new ActivityRecordInsertCommand(
            idGenerator.nextId(),
            customerId,
            opportunityId,
            taskId,
            contactIds,
            normalizedTitle,
            activityType,
            trimToNull(safeRequest.activityPurpose()),
            activityTime,
            normalizedContent,
            trimToNull(safeRequest.customerFeedback()),
            trimToNull(safeRequest.followResult()),
            nextFollowTime,
            trimToNull(safeRequest.locationText()),
            creatorId
        );

        return activityRecordRepository.create(command);
    }

    public List<OpportunityDto> getOpportunities(long customerId) {
        getCustomer(customerId);
        return customerReadRepository.findOpportunitiesByCustomerId(customerId);
    }

    public List<TaskDto> getTasks(long customerId) {
        getCustomer(customerId);
        return customerReadRepository.findTasksByCustomerId(customerId);
    }

    public List<ApprovalRequestDto> getApprovals(long customerId) {
        getCustomer(customerId);
        return customerReadRepository.findApprovalsByCustomerId(customerId);
    }

    public CustomerDuplicateCheckResponse duplicateCheck(CustomerDuplicateCheckRequest request) {
        NormalizedDuplicateCheckRequest normalized = NormalizedDuplicateCheckRequest.from(request);
        List<CustomerDuplicateMatchDto> matches = new ArrayList<>();
        Long excludedCustomerId = normalized.customerId();

        if (excludedCustomerId != null && customerReadRepository.findById(excludedCustomerId).isEmpty()) {
            matches.add(CustomerDuplicateMatchDto.error(
                "编辑查重客户不存在: " + excludedCustomerId,
                "CHECK_CUSTOMER_ID"
            ));
            return toDuplicateCheckResponse(matches);
        }

        boolean hasAnySearchCriteria = false;

        if (normalized.customerName() != null) {
            ParentResolution parentResolution = resolveParent(normalized);
            if (parentResolution.errorMessage() != null) {
                matches.add(CustomerDuplicateMatchDto.error(parentResolution.errorMessage(), "COMPLETE_REQUIRED_FIELDS"));
            } else {
                hasAnySearchCriteria = true;
                customerReadRepository.findDuplicateByNameAndParent(
                        normalized.customerName(),
                        parentResolution.parentCustomerId(),
                        excludedCustomerId
                    )
                    .stream()
                    .map(match -> match.withReason(
                        "客户名称与上级客户重复",
                        "BLOCK_OR_MANAGER_OVERRIDE",
                        100
                    ))
                    .forEach(matches::add);
            }
        }

        if (normalized.contactMobile() != null) {
            hasAnySearchCriteria = true;
            customerReadRepository.findDuplicateByContactMobile(normalized.contactMobile(), excludedCustomerId)
                .stream()
                .map(match -> match.withReason("联系人手机号重复", "BLOCK_OR_MANAGER_OVERRIDE", 100))
                .forEach(matches::add);
        }

        if (normalized.unifiedSocialCreditCode() != null) {
            hasAnySearchCriteria = true;
            customerReadRepository.findDuplicateByUnifiedSocialCreditCode(
                    normalized.unifiedSocialCreditCode(),
                    excludedCustomerId
                )
                .stream()
                .map(match -> match.withReason("统一社会信用代码重复", "BLOCK_OR_MANAGER_OVERRIDE", 100))
                .forEach(matches::add);
        }

        if (normalized.customerShortName() != null) {
            hasAnySearchCriteria = true;
            customerReadRepository.findDuplicateByShortName(normalized.customerShortName(), excludedCustomerId)
                .stream()
                .map(match -> match.withReason("客户简称相似", "WARN_ONLY", 60))
                .forEach(matches::add);
        }

        if (!hasAnySearchCriteria && matches.isEmpty()) {
            matches.add(CustomerDuplicateMatchDto.error(
                "请至少提供客户名称+上级客户、联系人手机号、统一社会信用代码或客户简称之一",
                "COMPLETE_REQUIRED_FIELDS"
            ));
        }

        return toDuplicateCheckResponse(matches);
    }

    private CustomerTreeNodeDto toTreeNode(CustomerDto customer, Map<Long, List<CustomerDto>> childrenByParentId) {
        List<CustomerTreeNodeDto> children = childrenByParentId.getOrDefault(customer.id(), List.of()).stream()
            .sorted(Comparator.comparingLong(CustomerDto::id))
            .map(child -> toTreeNode(child, childrenByParentId))
            .collect(Collectors.toCollection(ArrayList::new));

        return CustomerTreeNodeDto.from(customer, children);
    }

    private void validateContactsBelongToCustomer(long customerId, List<Long> contactIds) {
        if (contactIds.isEmpty()) {
            return;
        }
        Set<Long> existingContactIds = new LinkedHashSet<>(
            activityRecordRepository.findContactIdsByCustomerId(customerId, contactIds)
        );
        List<Long> missingContactIds = contactIds.stream()
            .filter(contactId -> !existingContactIds.contains(contactId))
            .toList();
        if (!missingContactIds.isEmpty()) {
            throw new BadRequestException("联系人不属于当前客户: " + missingContactIds);
        }
    }

    private List<Long> normalizeIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return ids.stream()
            .filter(id -> id != null)
            .collect(Collectors.toCollection(LinkedHashSet::new))
            .stream()
            .toList();
    }

    private LocalDateTime parseRequiredDateTime(String value, String fieldName) {
        String normalizedValue = trimToNull(value);
        if (normalizedValue == null) {
            throw new BadRequestException(fieldName + "不能为空");
        }
        return parseDateTime(normalizedValue, fieldName);
    }

    private LocalDateTime parseOptionalDateTime(String value, String fieldName) {
        String normalizedValue = trimToNull(value);
        return normalizedValue == null ? null : parseDateTime(normalizedValue, fieldName);
    }

    private LocalDateTime parseDateTime(String value, String fieldName) {
        try {
            return LocalDateTime.parse(value, MINUTE_FORMATTER);
        } catch (DateTimeParseException exception) {
            throw new BadRequestException(fieldName + "格式无效，请使用 yyyy-MM-dd HH:mm");
        }
    }

    private String deriveTitleFromContent(String content) {
        if (content.length() <= MAX_TITLE_LENGTH) {
            return content;
        }
        return content.substring(0, MAX_TITLE_LENGTH);
    }

    static String formatMinute(LocalDateTime value) {
        return value == null ? null : value.format(MINUTE_FORMATTER);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private CustomerDuplicateCheckResponse toDuplicateCheckResponse(List<CustomerDuplicateMatchDto> matches) {
        boolean hasStrongDuplicate = matches.stream()
            .anyMatch(match -> "STRONG".equals(match.duplicateLevel()));
        boolean hasWeakDuplicate = matches.stream()
            .anyMatch(match -> "WEAK".equals(match.duplicateLevel()));

        return new CustomerDuplicateCheckResponse(hasStrongDuplicate, hasWeakDuplicate, matches);
    }

    private ParentResolution resolveParent(NormalizedDuplicateCheckRequest request) {
        if (request.parentCustomerId() != null) {
            return new ParentResolution(request.parentCustomerId(), null);
        }
        if (request.parentCustomerName() == null) {
            return new ParentResolution(null, "客户名称查重需要提供上级客户ID或唯一上级客户名称");
        }

        List<Long> parentIds = customerReadRepository.findParentCustomerIdsByName(request.parentCustomerName());
        if (parentIds.isEmpty()) {
            return new ParentResolution(null, "上级客户不存在: " + request.parentCustomerName());
        }
        if (parentIds.size() > 1) {
            return new ParentResolution(null, "上级客户名称不唯一，请改用 parentCustomerId");
        }
        return new ParentResolution(parentIds.getFirst(), null);
    }

    private record ParentResolution(Long parentCustomerId, String errorMessage) {
    }

    private record NormalizedDuplicateCheckRequest(
        Long customerId,
        String customerName,
        Long parentCustomerId,
        String parentCustomerName,
        String contactMobile,
        String unifiedSocialCreditCode,
        String customerShortName
    ) {

        static NormalizedDuplicateCheckRequest from(CustomerDuplicateCheckRequest request) {
            if (request == null) {
                return new NormalizedDuplicateCheckRequest(null, null, null, null, null, null, null);
            }
            String contactMobile = firstPresent(request.contactMobile(), request.mobile());
            return new NormalizedDuplicateCheckRequest(
                request.customerId(),
                trimToNull(request.customerName()),
                request.parentCustomerId(),
                trimToNull(request.parentCustomerName()),
                trimToNull(contactMobile),
                trimToNull(request.unifiedSocialCreditCode()),
                trimToNull(request.customerShortName())
            );
        }

        private static String firstPresent(String first, String second) {
            String normalizedFirst = trimToNull(first);
            return normalizedFirst == null ? second : normalizedFirst;
        }

        private static String trimToNull(String value) {
            if (value == null) {
                return null;
            }
            String trimmed = value.trim();
            return trimmed.isEmpty() ? null : trimmed;
        }
    }
}
