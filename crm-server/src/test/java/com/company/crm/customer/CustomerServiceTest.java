package com.company.crm.customer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.company.crm.common.exception.BadRequestException;
import com.company.crm.common.exception.ResourceNotFoundException;
import com.company.crm.common.id.IdGenerator;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CustomerServiceTest {

    private final FakeActivityRecordRepository activityRecordRepository = new FakeActivityRecordRepository();
    private final CustomerService customerService = new CustomerService(
        new FakeCustomerReadRepository(),
        new DemoCustomerRepository(),
        activityRecordRepository,
        fixedIdGenerator()
    );

    @Test
    void customerTreeUsesReadRepositoryRows() {
        List<CustomerTreeNodeDto> tree = customerService.getCustomerTree();

        assertEquals(1, tree.size());
        assertEquals("根客户", tree.getFirst().customerName());
        assertEquals("子客户", tree.getFirst().children().getFirst().customerName());
    }

    @Test
    void customerDetailUsesReadRepositoryById() {
        CustomerDto customer = customerService.getCustomer(2);

        assertEquals("子客户", customer.customerName());
        assertEquals("子客户群", customer.wechat());
    }

    @Test
    void customerDetailThrowsNotFoundWhenRepositoryReturnsEmpty() {
        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> customerService.getCustomer(999)
        );

        assertEquals("客户不存在: 999", exception.getMessage());
    }

    @Test
    void customerTasksUseReadRepositoryRows() {
        List<TaskDto> tasks = customerService.getTasks(2);

        assertEquals(1, tasks.size());
        assertEquals("测试任务", tasks.getFirst().taskTitle());
        assertEquals("重要", tasks.getFirst().priority());
        assertEquals("测试下一步任务动作", tasks.getFirst().nextAction());
    }

    @Test
    void customerApprovalsUseReadRepositoryRows() {
        List<ApprovalRequestDto> approvals = customerService.getApprovals(2);

        assertEquals(1, approvals.size());
        assertEquals("测试审批", approvals.getFirst().approvalType());
        assertEquals("测试申请原因", approvals.getFirst().reason());
        assertEquals("待审批", approvals.getFirst().status());
    }

    @Test
    void duplicateCheckUsesReadRepositoryRows() {
        CustomerDuplicateCheckResponse response = customerService.duplicateCheck(new CustomerDuplicateCheckRequest(
            null,
            "子客户",
            1L,
            null,
            null,
            null,
            null,
            null
        ));

        assertEquals(true, response.hasStrongDuplicate());
        assertEquals(1, response.matches().size());
        assertEquals(2L, response.matches().getFirst().customerId());
        assertEquals("客户名称与上级客户重复", response.matches().getFirst().matchReasons().getFirst());
    }

    @Test
    void createActivityUsesGeneratedIdAndRepositoryCreatePath() {
        ActivityRecordDto created = customerService.createActivityRecord(2, new ActivityRecordCreateRequest(
            null,
            List.of(101L),
            "拜访",
            "跟进项目",
            "2026-06-23 09:30",
            "测试新增活动",
            "测试新增内容",
            "客户反馈",
            "需再次跟进",
            "2026-06-30 09:00",
            201L,
            null,
            "测试地点",
            3L
        ));

        assertEquals(900001L, created.id());
        assertEquals(2L, created.customerId());
        assertEquals(201L, created.opportunityId());
        assertEquals(List.of(101L), created.contactIds());
        assertEquals("测试新增活动", created.title());
        assertEquals("拜访", created.activityType());
        assertEquals("2026-06-23 09:30", created.activityTime());
        assertEquals("2026-06-30 09:00", created.nextFollowTime());
        assertEquals("侯志刚", created.creatorName());
    }

    @Test
    void createActivityThrowsBadRequestWhenContactDoesNotBelongToCustomer() {
        BadRequestException exception = assertThrows(
            BadRequestException.class,
            () -> customerService.createActivityRecord(2, validCreateActivityRequest(List.of(101L, 999L), 201L))
        );

        assertEquals("联系人不属于当前客户: [999]", exception.getMessage());
        assertEquals(0, activityRecordRepository.createCount);
    }

    @Test
    void createActivityThrowsBadRequestWhenOpportunityDoesNotBelongToCustomer() {
        BadRequestException exception = assertThrows(
            BadRequestException.class,
            () -> customerService.createActivityRecord(2, validCreateActivityRequest(List.of(101L), 999L))
        );

        assertEquals("销售机会不属于当前客户: 999", exception.getMessage());
        assertEquals(0, activityRecordRepository.createCount);
    }

    @Test
    void createActivityDefaultsCreatorIdToSeedUserOneWhenMissing() {
        ActivityRecordDto created = customerService.createActivityRecord(2, new ActivityRecordCreateRequest(
            null,
            List.of(),
            "电话",
            null,
            "2026-06-23 09:30",
            "只传标题",
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null
        ));

        assertEquals("老板", created.creatorName());
        assertEquals(1L, activityRecordRepository.lastCommand.creatorId());
        assertEquals("只传标题", activityRecordRepository.lastCommand.content());
    }

    @Test
    void createActivityDerivesBoundedTitleWhenOnlyContentIsProvided() {
        String longContent = "补充现场设备参数和预算范围。".repeat(20);

        ActivityRecordDto created = customerService.createActivityRecord(2, new ActivityRecordCreateRequest(
            null,
            List.of(),
            "微信",
            null,
            "2026-06-23 09:30",
            null,
            longContent,
            null,
            null,
            null,
            null,
            null,
            null,
            3L
        ));

        assertEquals(200, created.title().length());
        assertEquals(longContent, created.content());
    }

    private ActivityRecordCreateRequest validCreateActivityRequest(List<Long> contactIds, Long opportunityId) {
        return new ActivityRecordCreateRequest(
            null,
            contactIds,
            "拜访",
            "跟进项目",
            "2026-06-23 09:30",
            "测试新增活动",
            "测试新增内容",
            null,
            null,
            null,
            opportunityId,
            null,
            null,
            3L
        );
    }

    private static IdGenerator fixedIdGenerator() {
        return () -> 900001L;
    }

    private static class FakeCustomerReadRepository implements CustomerReadRepository {
        private final List<CustomerDto> customers = List.of(
            new CustomerDto(
                1,
                "根客户",
                null,
                "集团",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                "A(重点客户)",
                "测试",
                "根客户群",
                "测试负责人",
                "正常",
                "2026-06-01 10:00",
                null,
                "2026-06-01 10:00",
                null,
                "ORGANIZATION",
                false,
                0,
                false,
                null
            ),
            new CustomerDto(
                2,
                "子客户",
                null,
                "水厂",
                1L,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                "B(普通客户)",
                "测试",
                "子客户群",
                "测试负责人",
                "正常",
                "2026-06-02 10:00",
                null,
                "2026-06-02 10:00",
                null,
                "CUSTOMER",
                true,
                1,
                true,
                "2026-06-12 10:30"
            )
        );

        @Override
        public List<CustomerDto> findAll() {
            return customers;
        }

        @Override
        public Optional<CustomerDto> findById(long id) {
            return customers.stream()
                .filter(customer -> customer.id() == id)
                .findFirst();
        }

        @Override
        public List<ContactDto> findContactsByCustomerId(long customerId) {
            return List.of(
                new ContactDto(
                    101,
                    customerId,
                    "测试联系人",
                    "13800000000",
                    null,
                    "test-wechat",
                    "测试部门",
                    "测试岗位",
                    "测试角色",
                    "影响人",
                    true,
                    "正常"
                )
            );
        }

        @Override
        public List<ActivityRecordDto> findActivityRecordsByCustomerId(long customerId) {
            return List.of(
                new ActivityRecordDto(
                    301,
                    customerId,
                    201L,
                    List.of(101L),
                    "测试活动",
                    "电话",
                    "维护关系",
                    "2026-06-12 10:30",
                    "测试内容",
                    null,
                    "有意向",
                    null,
                    "测试负责人"
                )
            );
        }

        @Override
        public List<OpportunityDto> findOpportunitiesByCustomerId(long customerId) {
            return List.of(
                new OpportunityDto(
                    201,
                    customerId,
                    "测试机会",
                    "测试负责人",
                    BigDecimal.valueOf(100000),
                    "2026-12-31",
                    "初步接洽 10%",
                    10,
                    "进行中",
                    "测试来源",
                    "测试下一步",
                    null
                )
            );
        }

        @Override
        public List<TaskDto> findTasksByCustomerId(long customerId) {
            return List.of(
                new TaskDto(
                    401,
                    customerId,
                    201L,
                    "测试任务",
                    "补充资料",
                    "测试指派人",
                    "测试执行人",
                    "2026-06-26 18:00",
                    "进行中",
                    "重要",
                    "测试任务内容",
                    "测试下一步任务动作"
                )
            );
        }

        @Override
        public List<ApprovalRequestDto> findApprovalsByCustomerId(long customerId) {
            return List.of(
                new ApprovalRequestDto(
                    501,
                    customerId,
                    "测试申请人",
                    "测试审批",
                    "测试申请原因",
                    "待审批",
                    "2026-06-21 09:12",
                    "测试审批人",
                    "测试备注"
                )
            );
        }

        @Override
        public List<CustomerDuplicateMatchDto> findDuplicateByNameAndParent(
            String customerName,
            Long parentCustomerId,
            Long excludedCustomerId
        ) {
            return customers.stream()
                .filter(customer -> customer.customerName().equals(customerName))
                .filter(customer -> parentCustomerId.equals(customer.parentCustomerId()))
                .map(customer -> new CustomerDuplicateMatchDto(
                    "NAME_PARENT",
                    "STRONG",
                    null,
                    customer.id(),
                    customer.customerName(),
                    customer.parentCustomerId(),
                    "根客户",
                    customer.customerShortName(),
                    "customerName",
                    customerName,
                    null,
                    null,
                    customer.ownerName(),
                    customer.status(),
                    List.of(),
                    null,
                    0
                ))
                .toList();
        }

        @Override
        public List<CustomerDuplicateMatchDto> findDuplicateByContactMobile(
            String contactMobile,
            Long excludedCustomerId
        ) {
            return List.of();
        }

        @Override
        public List<CustomerDuplicateMatchDto> findDuplicateByUnifiedSocialCreditCode(
            String unifiedSocialCreditCode,
            Long excludedCustomerId
        ) {
            return List.of();
        }

        @Override
        public List<CustomerDuplicateMatchDto> findDuplicateByShortName(
            String customerShortName,
            Long excludedCustomerId
        ) {
            return List.of();
        }

        @Override
        public List<Long> findParentCustomerIdsByName(String parentCustomerName) {
            return customers.stream()
                .filter(customer -> customer.customerName().equals(parentCustomerName))
                .map(CustomerDto::id)
                .toList();
        }
    }

    private static class FakeActivityRecordRepository implements ActivityRecordRepository {

        private int createCount;
        private ActivityRecordInsertCommand lastCommand;

        @Override
        public boolean isEnabledActivityType(String activityType) {
            return List.of("拜访", "电话", "微信", "会议", "来电", "其他").contains(activityType);
        }

        @Override
        public List<Long> findContactIdsByCustomerId(long customerId, List<Long> contactIds) {
            return contactIds.stream()
                .filter(contactId -> contactId == 101L)
                .toList();
        }

        @Override
        public boolean opportunityBelongsToCustomer(long customerId, long opportunityId) {
            return opportunityId == 201L;
        }

        @Override
        public boolean taskBelongsToCustomer(long customerId, long taskId) {
            return taskId == 401L;
        }

        @Override
        public boolean userExists(long userId) {
            return userId >= 1 && userId <= 5;
        }

        @Override
        public ActivityRecordDto create(ActivityRecordInsertCommand command) {
            createCount++;
            lastCommand = command;
            return new ActivityRecordDto(
                command.id(),
                command.customerId(),
                command.opportunityId(),
                command.contactIds(),
                command.title(),
                command.activityType(),
                command.activityPurpose(),
                CustomerService.formatMinute(command.activityTime()),
                command.content(),
                command.customerFeedback(),
                command.followResult(),
                CustomerService.formatMinute(command.nextFollowTime()),
                creatorName(command.creatorId())
            );
        }

        private String creatorName(long creatorId) {
            return switch ((int) creatorId) {
                case 1 -> "老板";
                case 3 -> "侯志刚";
                default -> null;
            };
        }
    }
}
