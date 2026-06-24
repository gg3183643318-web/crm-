package com.company.crm.customer;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

@Repository
public class DemoCustomerRepository {

    private final List<CustomerDto> customers = List.of(
        new CustomerDto(
            1,
            "龙岗水务集团",
            "龙岗水务",
            "集团",
            null,
            null,
            null,
            "水务/环保",
            "广东省",
            "深圳市",
            null,
            null,
            "A(重点客户)",
            "Excel导入",
            "龙岗水务企业微信",
            "侯志刚",
            "正常",
            "2026-06-07 21:49",
            "2026-06-30 09:00",
            "2026-05-06 09:18",
            null,
            "ORGANIZATION",
            false,
            0,
            false,
            null
        ),
        new CustomerDto(
            2,
            "龙城水务",
            "龙城",
            "水司",
            1L,
            null,
            null,
            "水务/环保",
            null,
            "深圳市",
            null,
            null,
            "A(重点客户)",
            "Excel导入",
            "龙城水务客户群",
            "侯志刚",
            "正常",
            "2026-06-12 10:30",
            "2026-06-26 18:00",
            "2026-05-06 09:21",
            null,
            "ORGANIZATION",
            false,
            0,
            false,
            null
        ),
        new CustomerDto(
            3,
            "中心城水厂",
            "中心城",
            "水厂",
            2L,
            null,
            "13972716789",
            null,
            "广东省",
            "深圳市",
            "龙岗区",
            "深圳市龙岗区中心城水厂",
            "B(普通客户)",
            "Excel导入",
            "中心城水厂客户群",
            "侯志刚",
            "正常",
            "2026-06-12 10:30",
            "2026-06-30 09:00",
            "2026-05-06 09:24",
            "从集团关系表导入，联系人较完整，已有改造机会。",
            "CUSTOMER",
            true,
            3,
            true,
            "2026-06-12 10:30"
        ),
        new CustomerDto(
            4,
            "獭湖水厂",
            null,
            "水厂",
            2L,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            "C(潜在客户)",
            "Excel导入",
            null,
            "侯志刚",
            "正常",
            "2026-06-05 14:20",
            "2026-07-02 10:00",
            "2026-05-06 09:28",
            null,
            "ORGANIZATION",
            false,
            0,
            false,
            null
        ),
        new CustomerDto(
            5,
            "横岗水司",
            null,
            "水司",
            1L,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            "B(普通客户)",
            "Excel导入",
            null,
            null,
            "公海",
            "2026-05-11 17:29",
            null,
            "2026-05-06 09:31",
            "原负责人离职后进入公海，主管待分配。",
            "CUSTOMER",
            true,
            0,
            true,
            null
        ),
        new CustomerDto(
            6,
            "荷坳水厂",
            null,
            "水厂",
            5L,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            "B(普通客户)",
            "离职继承",
            null,
            null,
            "待分配",
            "2026-05-11 17:29",
            null,
            "2026-05-06 09:35",
            null,
            "ORGANIZATION",
            false,
            0,
            false,
            null
        )
    );

    private final List<ContactDto> contacts = List.of(
        new ContactDto(
            101,
            3,
            "徐耀琳",
            "13713917218",
            null,
            "xyl-water",
            "管网部",
            "部长",
            "管网部部长",
            "影响人",
            false,
            "正常"
        ),
        new ContactDto(
            102,
            3,
            "许龙",
            "13590146030",
            null,
            null,
            "生产部",
            "部长",
            "生产部部长",
            "使用人",
            false,
            "正常"
        ),
        new ContactDto(
            103,
            3,
            "邓海波",
            "13691768203",
            null,
            null,
            null,
            "厂长",
            "厂长",
            "关键决策人",
            true,
            "正常"
        )
    );

    private final List<ActivityRecordDto> activityRecords = List.of(
        new ActivityRecordDto(
            301,
            3,
            201L,
            List.of(101L, 103L),
            "拜访中心城水厂，了解加药系统改造计划",
            "拜访",
            "搜索项目",
            "2026-06-07 21:49",
            "与管网部徐部长、邓厂长沟通，客户年内可能有加药系统改造需求，预算尚未最终确定。",
            "客户希望先看初步方案和同类案例。",
            "需再次跟进",
            "2026-06-30 09:00",
            "侯志刚"
        ),
        new ActivityRecordDto(
            302,
            3,
            null,
            List.of(102L),
            "电话确认生产部现有设备情况",
            "电话",
            "维护关系",
            "2026-06-12 10:30",
            "许部长反馈现有设备运行稳定，但后续有节能改造方向。",
            null,
            "有意向",
            null,
            "肖又兵"
        )
    );

    private final List<OpportunityDto> opportunities = List.of(
        new OpportunityDto(
            201,
            3,
            "中心城水厂加药系统改造项目",
            "侯志刚",
            BigDecimal.valueOf(350000),
            "2026-12-31",
            "初步接洽 10%",
            10,
            "进行中",
            "客户维护产生",
            "补充现场设备参数和预算范围",
            "2026-06-12 10:30"
        )
    );

    private final List<TaskDto> tasks = List.of(
        new TaskDto(
            401,
            3,
            201L,
            "本周补充中心城水厂改造需求",
            "补充资料",
            "老板",
            "侯志刚",
            "2026-06-26 18:00",
            "进行中",
            "紧急",
            "确认预算范围、现场设备参数和决策链。",
            "补充预算范围和现场设备参数"
        )
    );

    private final List<ApprovalRequestDto> approvals = List.of(
        new ApprovalRequestDto(
            504,
            3,
            "侯志刚",
            "客户折扣申请",
            "中心城水厂加药系统改造项目需要提前申请报价折扣。",
            "待审批",
            "2026-06-22 10:15",
            "销售主管",
            "用于客户工作台审批演示数据，待数据库 seed 对齐。"
        )
    );

    public List<CustomerDto> findAll() {
        return customers;
    }

    public Optional<CustomerDto> findById(long id) {
        return customers.stream()
            .filter(customer -> customer.id() == id)
            .findFirst();
    }

    public List<ContactDto> findContactsByCustomerId(long customerId) {
        return contacts.stream()
            .filter(contact -> contact.customerId() == customerId)
            .toList();
    }

    public List<ActivityRecordDto> findActivityRecordsByCustomerId(long customerId) {
        return activityRecords.stream()
            .filter(activityRecord -> activityRecord.customerId() == customerId)
            .toList();
    }

    public List<OpportunityDto> findOpportunitiesByCustomerId(long customerId) {
        return opportunities.stream()
            .filter(opportunity -> opportunity.customerId() == customerId)
            .toList();
    }

    public List<TaskDto> findTasksByCustomerId(long customerId) {
        return tasks.stream()
            .filter(task -> task.customerId() == customerId)
            .toList();
    }

    public List<ApprovalRequestDto> findApprovalsByCustomerId(long customerId) {
        return approvals.stream()
            .filter(approval -> approval.customerId() == customerId)
            .toList();
    }

    public List<CustomerDuplicateMatchDto> findDuplicateByNameAndParent(
        String customerName,
        Long parentCustomerId,
        Long excludedCustomerId
    ) {
        return customers.stream()
            .filter(customer -> isNotExcluded(customer, excludedCustomerId))
            .filter(customer -> customer.customerName().equals(customerName))
            .filter(customer -> parentCustomerId == null
                ? customer.parentCustomerId() == null
                : parentCustomerId.equals(customer.parentCustomerId()))
            .map(customer -> toDuplicateMatch(customer, "NAME_PARENT", "STRONG", "customerName", customerName))
            .toList();
    }

    public List<CustomerDuplicateMatchDto> findDuplicateByContactMobile(String contactMobile, Long excludedCustomerId) {
        return contacts.stream()
            .filter(contact -> contact.mobile() != null && contact.mobile().equals(contactMobile))
            .flatMap(contact -> findById(contact.customerId()).stream()
                .filter(customer -> isNotExcluded(customer, excludedCustomerId))
                .map(customer -> toDuplicateMatch(
                    customer,
                    "CONTACT_MOBILE",
                    "STRONG",
                    "contactMobile",
                    contactMobile,
                    contact.id(),
                    contact.name()
                )))
            .toList();
    }

    public List<CustomerDuplicateMatchDto> findDuplicateByUnifiedSocialCreditCode(
        String unifiedSocialCreditCode,
        Long excludedCustomerId
    ) {
        return customers.stream()
            .filter(customer -> isNotExcluded(customer, excludedCustomerId))
            .filter(customer -> customer.unifiedSocialCreditCode() != null)
            .filter(customer -> customer.unifiedSocialCreditCode().equals(unifiedSocialCreditCode))
            .map(customer -> toDuplicateMatch(
                customer,
                "CREDIT_CODE",
                "STRONG",
                "unifiedSocialCreditCode",
                unifiedSocialCreditCode
            ))
            .toList();
    }

    public List<CustomerDuplicateMatchDto> findDuplicateByShortName(String customerShortName, Long excludedCustomerId) {
        return customers.stream()
            .filter(customer -> isNotExcluded(customer, excludedCustomerId))
            .filter(customer -> customer.customerShortName() != null)
            .filter(customer -> customer.customerShortName().contains(customerShortName))
            .map(customer -> toDuplicateMatch(
                customer,
                "SHORT_NAME",
                "WEAK",
                "customerShortName",
                customerShortName
            ))
            .toList();
    }

    public List<Long> findParentCustomerIdsByName(String parentCustomerName) {
        return customers.stream()
            .filter(customer -> customer.customerName().equals(parentCustomerName))
            .map(CustomerDto::id)
            .limit(2)
            .toList();
    }

    private CustomerDuplicateMatchDto toDuplicateMatch(
        CustomerDto customer,
        String matchType,
        String duplicateLevel,
        String matchedField,
        String matchedValue
    ) {
        return toDuplicateMatch(customer, matchType, duplicateLevel, matchedField, matchedValue, null, null);
    }

    private CustomerDuplicateMatchDto toDuplicateMatch(
        CustomerDto customer,
        String matchType,
        String duplicateLevel,
        String matchedField,
        String matchedValue,
        Long contactId,
        String contactName
    ) {
        return new CustomerDuplicateMatchDto(
            matchType,
            duplicateLevel,
            null,
            customer.id(),
            customer.customerName(),
            customer.parentCustomerId(),
            findParentName(customer.parentCustomerId()),
            customer.customerShortName(),
            matchedField,
            matchedValue,
            contactId,
            contactName,
            customer.ownerName(),
            customer.status(),
            List.of(),
            null,
            0
        );
    }

    private String findParentName(Long parentCustomerId) {
        if (parentCustomerId == null) {
            return null;
        }
        return findById(parentCustomerId)
            .map(CustomerDto::customerName)
            .orElse(null);
    }

    private boolean isNotExcluded(CustomerDto customer, Long excludedCustomerId) {
        return excludedCustomerId == null || customer.id() != excludedCustomerId;
    }
}
