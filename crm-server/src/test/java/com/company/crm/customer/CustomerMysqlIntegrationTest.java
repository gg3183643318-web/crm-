package com.company.crm.customer;

import com.company.crm.common.id.IdGenerator;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
    "spring.autoconfigure.exclude=",
    "spring.datasource.url=${CRM_DB_URL:jdbc:mysql://host.docker.internal:3307/crm?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai}",
    "spring.datasource.username=${CRM_DB_USERNAME:crm_app}",
    "spring.datasource.password=${CRM_DB_PASSWORD:crm_app_123456}",
    "spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver",
    "crm.customer.repository=mysql"
})
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "CRM_MYSQL_INTEGRATION_TEST", matches = "true")
class CustomerMysqlIntegrationTest {

    private static final long CREATED_ACTIVITY_ID = 900001L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @TestConfiguration
    static class FixedIdGeneratorConfig {

        @Bean
        @Primary
        IdGenerator fixedIdGenerator() {
            return () -> CREATED_ACTIVITY_ID;
        }
    }

    @BeforeEach
    void cleanupBefore() {
        cleanupCreatedActivity();
    }

    @AfterEach
    void cleanupAfter() {
        cleanupCreatedActivity();
    }

    @Test
    void customerDetailReadsSeedDataFromMysql() throws Exception {
        mockMvc.perform(get("/api/customers/3"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.customerName").value("中心城水厂"))
            .andExpect(jsonPath("$.data.wechat").value("中心城项目群"))
            .andExpect(jsonPath("$.data.nodeType").value("CUSTOMER"))
            .andExpect(jsonPath("$.data.isRealCustomer").value(true))
            .andExpect(jsonPath("$.data.contactCount").value(3))
            .andExpect(jsonPath("$.data.hasBusinessActivity").value(true))
            .andExpect(jsonPath("$.data.latestActivityTime").value("2026-06-12 10:30"));
    }

    @Test
    void customerTreeReadsSeedDataFromMysqlWithDecodedChineseFields() throws Exception {
        mockMvc.perform(get("/api/customers/tree"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.length()").value(3))
            .andExpect(jsonPath("$.data[0].customerName").value("龙岗水务集团"))
            .andExpect(jsonPath("$.data[0].nodeType").value("CUSTOMER"))
            .andExpect(jsonPath("$.data[0].isRealCustomer").value(true))
            .andExpect(jsonPath("$.data[0].contactCount").value(0))
            .andExpect(jsonPath("$.data[0].hasBusinessActivity").value(true))
            .andExpect(jsonPath("$.data[0].latestActivityTime").value("2026-06-19 15:00"))
            .andExpect(jsonPath("$.data[0].children[0].customerType").value("水司"))
            .andExpect(jsonPath("$.data[0].children[0].nodeType").value("CUSTOMER"))
            .andExpect(jsonPath("$.data[0].children[0].isRealCustomer").value(true))
            .andExpect(jsonPath("$.data[0].children[0].children[1].customerName").value("獭湖水厂"))
            .andExpect(jsonPath("$.data[0].children[1].children[0].status").value("待分配"));
    }

    @Test
    void contactsListReadsSeedDataFromMysqlForTopLevelModule() throws Exception {
        mockMvc.perform(get("/api/contacts"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.length()").value(7))
            .andExpect(jsonPath("$.data[0].contactId").value(103))
            .andExpect(jsonPath("$.data[0].name").value("邓海波"))
            .andExpect(jsonPath("$.data[0].mobile").value("13691768203"))
            .andExpect(jsonPath("$.data[0].title").value("厂长"))
            .andExpect(jsonPath("$.data[0].role").value("厂长"))
            .andExpect(jsonPath("$.data[0].influenceLevel").value("关键决策人"))
            .andExpect(jsonPath("$.data[0].isPrimary").value(true))
            .andExpect(jsonPath("$.data[0].customerId").value(3))
            .andExpect(jsonPath("$.data[0].customerName").value("中心城水厂"))
            .andExpect(jsonPath("$.data[0].customerType").value("水厂"))
            .andExpect(jsonPath("$.data[0].ownerName").value("侯志刚"))
            .andExpect(jsonPath("$.data[0].latestActivityTime").value("2026-06-07 21:49"))
            .andExpect(jsonPath("$.data[0].latestActivityTitle").value("拜访中心城水厂，了解加药系统改造计划"))
            .andExpect(jsonPath("$.data[1].contactId").value(101))
            .andExpect(jsonPath("$.data[1].name").value("徐耀琳"))
            .andExpect(jsonPath("$.data[1].wechat").value("xyl-water"))
            .andExpect(jsonPath("$.data[1].influenceLevel").value("影响人"))
            .andExpect(jsonPath("$.data[1].customerId").value(3))
            .andExpect(jsonPath("$.data[1].customerName").value("中心城水厂"))
            .andExpect(jsonPath("$.data[1].latestActivityTime").value("2026-06-07 21:49"))
            .andExpect(jsonPath("$.data[2].contactId").value(102))
            .andExpect(jsonPath("$.data[2].name").value("许龙"))
            .andExpect(jsonPath("$.data[2].latestActivityTime").value("2026-06-12 10:30"));
    }

    @Test
    void contactsListFiltersByCustomerIdFromMysql() throws Exception {
        mockMvc.perform(get("/api/contacts").param("customerId", "3"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.length()").value(3))
            .andExpect(jsonPath("$.data[0].contactId").value(103))
            .andExpect(jsonPath("$.data[0].customerId").value(3))
            .andExpect(jsonPath("$.data[1].contactId").value(101))
            .andExpect(jsonPath("$.data[1].customerId").value(3))
            .andExpect(jsonPath("$.data[2].contactId").value(102))
            .andExpect(jsonPath("$.data[2].customerId").value(3));
    }

    @Test
    void contactsListFiltersByKeywordFromMysql() throws Exception {
        mockMvc.perform(get("/api/contacts").param("keyword", "徐耀琳"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.length()").value(1))
            .andExpect(jsonPath("$.data[0].contactId").value(101))
            .andExpect(jsonPath("$.data[0].name").value("徐耀琳"))
            .andExpect(jsonPath("$.data[0].wechat").value("xyl-water"))
            .andExpect(jsonPath("$.data[0].customerId").value(3))
            .andExpect(jsonPath("$.data[0].customerName").value("中心城水厂"));
    }

    @Test
    void customerContactsReadSeedDataFromMysqlWithWechatAndInfluenceLevel() throws Exception {
        mockMvc.perform(get("/api/customers/3/contacts"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.length()").value(3))
            .andExpect(jsonPath("$.data[0].name").value("邓海波"))
            .andExpect(jsonPath("$.data[0].isPrimary").value(true))
            .andExpect(jsonPath("$.data[1].name").value("徐耀琳"))
            .andExpect(jsonPath("$.data[1].wechat").value("xyl-water"))
            .andExpect(jsonPath("$.data[1].influenceLevel").value("影响人"));
    }

    @Test
    void customerContactsReturnWrappedNotFoundWhenCustomerDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/customers/999/contacts"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value(404))
            .andExpect(jsonPath("$.message").value("客户不存在: 999"))
            .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void customerOpportunitiesReadSeedDataFromMysqlWithNextActionAndLatestActivityTime() throws Exception {
        mockMvc.perform(get("/api/customers/3/opportunities"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.length()").value(1))
            .andExpect(jsonPath("$.data[0].opportunityName").value("中心城水厂加药系统改造项目"))
            .andExpect(jsonPath("$.data[0].amount").value(350000.00))
            .andExpect(jsonPath("$.data[0].stage").value("初步接洽 10%"))
            .andExpect(jsonPath("$.data[0].winRate").value(10))
            .andExpect(jsonPath("$.data[0].nextAction").value("补充现场设备参数和预算范围"))
            .andExpect(jsonPath("$.data[0].latestActivityTime").value("2026-06-07 21:49"));
    }

    @Test
    void customerOpportunitiesReturnWrappedNotFoundWhenCustomerDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/customers/999/opportunities"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value(404))
            .andExpect(jsonPath("$.message").value("客户不存在: 999"))
            .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void customerActivitiesReadSeedDataFromMysqlWithContactIdsAndNextFollowTime() throws Exception {
        mockMvc.perform(get("/api/customers/3/activities"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.length()").value(2))
            .andExpect(jsonPath("$.data[0].id").value(302))
            .andExpect(jsonPath("$.data[0].title").value("电话确认生产部现有设备情况"))
            .andExpect(jsonPath("$.data[0].activityType").value("电话"))
            .andExpect(jsonPath("$.data[0].activityTime").value("2026-06-12 10:30"))
            .andExpect(jsonPath("$.data[0].contactIds[0]").value(102))
            .andExpect(jsonPath("$.data[1].id").value(301))
            .andExpect(jsonPath("$.data[1].title").value("拜访中心城水厂，了解加药系统改造计划"))
            .andExpect(jsonPath("$.data[1].activityType").value("拜访"))
            .andExpect(jsonPath("$.data[1].nextFollowTime").value("2026-06-30 09:00"))
            .andExpect(jsonPath("$.data[1].contactIds[0]").value(101))
            .andExpect(jsonPath("$.data[1].contactIds[1]").value(103));
    }

    @Test
    void customerActivitiesReturnWrappedNotFoundWhenCustomerDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/customers/999/activities"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value(404))
            .andExpect(jsonPath("$.message").value("客户不存在: 999"))
            .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void createCustomerActivityWritesMysqlAndCanBeReadBack() throws Exception {
        mockMvc.perform(post("/api/customers/3/activities")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "contactIds": [101, 103],
                      "activityType": "拜访",
                      "activityPurpose": "跟进项目",
                      "activityTime": "2026-06-23 09:30",
                      "title": "新增中心城水厂现场拜访",
                      "content": "补充现场设备参数和预算范围。",
                      "customerFeedback": "客户希望本周收到初步方案。",
                      "followResult": "需再次跟进",
                      "nextFollowTime": "2026-06-30 09:00",
                      "opportunityId": 201,
                      "creatorId": 3,
                      "locationText": "深圳市龙岗区中心城水厂"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.id").value(CREATED_ACTIVITY_ID))
            .andExpect(jsonPath("$.data.customerId").value(3))
            .andExpect(jsonPath("$.data.opportunityId").value(201))
            .andExpect(jsonPath("$.data.contactIds.length()").value(2))
            .andExpect(jsonPath("$.data.contactIds[0]").value(101))
            .andExpect(jsonPath("$.data.contactIds[1]").value(103))
            .andExpect(jsonPath("$.data.activityType").value("拜访"))
            .andExpect(jsonPath("$.data.activityTime").value("2026-06-23 09:30"))
            .andExpect(jsonPath("$.data.title").value("新增中心城水厂现场拜访"))
            .andExpect(jsonPath("$.data.nextFollowTime").value("2026-06-30 09:00"))
            .andExpect(jsonPath("$.data.creatorName").value("侯志刚"));

        mockMvc.perform(get("/api/customers/3/activities"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data[0].id").value(CREATED_ACTIVITY_ID))
            .andExpect(jsonPath("$.data[0].contactIds[0]").value(101))
            .andExpect(jsonPath("$.data[0].contactIds[1]").value(103))
            .andExpect(jsonPath("$.data[0].title").value("新增中心城水厂现场拜访"))
            .andExpect(jsonPath("$.data[0].nextFollowTime").value("2026-06-30 09:00"));
    }

    @Test
    void customerTasksReadSeedDataFromMysqlWithPriorityNextActionAndOpportunityId() throws Exception {
        mockMvc.perform(get("/api/customers/3/tasks"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.length()").value(1))
            .andExpect(jsonPath("$.data[0].id").value(401))
            .andExpect(jsonPath("$.data[0].opportunityId").value(201))
            .andExpect(jsonPath("$.data[0].taskTitle").value("本周补充中心城水厂改造需求"))
            .andExpect(jsonPath("$.data[0].assignerName").value("老板"))
            .andExpect(jsonPath("$.data[0].executorName").value("侯志刚"))
            .andExpect(jsonPath("$.data[0].priority").value("紧急"))
            .andExpect(jsonPath("$.data[0].nextAction").value("补充预算范围和现场设备参数"));
    }

    @Test
    void customerTasksReadMysqlOnlyCustomerTaskWithNullableOpportunityId() throws Exception {
        mockMvc.perform(get("/api/customers/7/tasks"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.length()").value(1))
            .andExpect(jsonPath("$.data[0].id").value(402))
            .andExpect(jsonPath("$.data[0].opportunityId").doesNotExist())
            .andExpect(jsonPath("$.data[0].taskTitle").value("跟进武汉某水务公司潜在改造计划"))
            .andExpect(jsonPath("$.data[0].taskType").value("电话跟进"))
            .andExpect(jsonPath("$.data[0].priority").value("重要"))
            .andExpect(jsonPath("$.data[0].nextAction").value("电话询问王主任下半年预算节点"));
    }

    @Test
    void customerTasksReturnWrappedNotFoundWhenCustomerDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/customers/999/tasks"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value(404))
            .andExpect(jsonPath("$.message").value("客户不存在: 999"))
            .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void customerApprovalsReadSeedDataFromMysqlWithApplicantApproverAndReason() throws Exception {
        mockMvc.perform(get("/api/customers/5/approvals"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.length()").value(1))
            .andExpect(jsonPath("$.data[0].id").value(501))
            .andExpect(jsonPath("$.data[0].customerId").value(5))
            .andExpect(jsonPath("$.data[0].applicantName").value("肖又兵"))
            .andExpect(jsonPath("$.data[0].approvalType").value("领取公海客户"))
            .andExpect(jsonPath("$.data[0].reason").value("近期与横岗水司有联系，申请领取继续跟进。"))
            .andExpect(jsonPath("$.data[0].status").value("待审批"))
            .andExpect(jsonPath("$.data[0].applyTime").value("2026-06-21 09:12"))
            .andExpect(jsonPath("$.data[0].approverName").value("销售主管"))
            .andExpect(jsonPath("$.data[0].remark").doesNotExist());
    }

    @Test
    void customerThreeApprovalsReturnEmptyArrayForCurrentMysqlSeed() throws Exception {
        mockMvc.perform(get("/api/customers/3/approvals"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.length()").value(0));
    }

    @Test
    void customerApprovalsReturnWrappedNotFoundWhenCustomerDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/customers/999/approvals"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value(404))
            .andExpect(jsonPath("$.message").value("客户不存在: 999"))
            .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void publicPoolCustomersReadSeedDataFromMysql() throws Exception {
        mockMvc.perform(get("/api/public-pool/customers"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.length()").value(1))
            .andExpect(jsonPath("$.data[0].customerId").value(5))
            .andExpect(jsonPath("$.data[0].customerName").value("横岗水司"))
            .andExpect(jsonPath("$.data[0].customerType").value("水司"))
            .andExpect(jsonPath("$.data[0].customerSource").value("Excel导入"))
            .andExpect(jsonPath("$.data[0].ownerName").doesNotExist())
            .andExpect(jsonPath("$.data[0].status").value("公海"))
            .andExpect(jsonPath("$.data[0].lastFollowTime").value("2026-05-11 17:29"))
            .andExpect(jsonPath("$.data[0].enterReason").value("Excel导入后暂未分配负责人"))
            .andExpect(jsonPath("$.data[0].enterTime").value("2026-06-01 09:30"))
            .andExpect(jsonPath("$.data[0].enterByName").value("销售主管"))
            .andExpect(jsonPath("$.data[0].approvalId").value(501))
            .andExpect(jsonPath("$.data[0].approvalStatus").value("待审批"));
    }

    @Test
    void duplicateCheckFindsStrongNameParentMatchFromMysqlSeed() throws Exception {
        mockMvc.perform(post("/api/customers/duplicate-check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "customerName": "中心城水厂",
                      "parentCustomerId": 2
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.hasStrongDuplicate").value(true))
            .andExpect(jsonPath("$.data.hasWeakDuplicate").value(false))
            .andExpect(jsonPath("$.data.matches[0].customerId").value(3))
            .andExpect(jsonPath("$.data.matches[0].customerName").value("中心城水厂"))
            .andExpect(jsonPath("$.data.matches[0].parentCustomerName").value("龙城水务"))
            .andExpect(jsonPath("$.data.matches[0].ownerName").value("侯志刚"))
            .andExpect(jsonPath("$.data.matches[0].duplicateLevel").value("STRONG"))
            .andExpect(jsonPath("$.data.matches[0].matchReasons[0]").value("客户名称与上级客户重复"))
            .andExpect(jsonPath("$.data.matches[0].recommendedAction").value("BLOCK_OR_MANAGER_OVERRIDE"))
            .andExpect(jsonPath("$.data.matches[0].confidence").value(100));
    }

    @Test
    void duplicateCheckFindsStrongContactMobileMatchFromMysqlSeed() throws Exception {
        mockMvc.perform(post("/api/customers/duplicate-check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "contactMobile": "13713917218"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.hasStrongDuplicate").value(true))
            .andExpect(jsonPath("$.data.matches[0].customerId").value(3))
            .andExpect(jsonPath("$.data.matches[0].customerName").value("中心城水厂"))
            .andExpect(jsonPath("$.data.matches[0].contactId").value(101))
            .andExpect(jsonPath("$.data.matches[0].contactName").value("徐耀琳"))
            .andExpect(jsonPath("$.data.matches[0].duplicateLevel").value("STRONG"))
            .andExpect(jsonPath("$.data.matches[0].matchReasons[0]").value("联系人手机号重复"))
            .andExpect(jsonPath("$.data.matches[0].confidence").value(100));
    }

    @Test
    void duplicateCheckFindsWeakShortNameMatchFromMysqlSeed() throws Exception {
        mockMvc.perform(post("/api/customers/duplicate-check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "customerShortName": "中心"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.hasStrongDuplicate").value(false))
            .andExpect(jsonPath("$.data.hasWeakDuplicate").value(true))
            .andExpect(jsonPath("$.data.matches[0].customerId").value(3))
            .andExpect(jsonPath("$.data.matches[0].customerName").value("中心城水厂"))
            .andExpect(jsonPath("$.data.matches[0].customerShortName").value("中心城"))
            .andExpect(jsonPath("$.data.matches[0].duplicateLevel").value("WEAK"))
            .andExpect(jsonPath("$.data.matches[0].matchReasons[0]").value("客户简称相似"))
            .andExpect(jsonPath("$.data.matches[0].recommendedAction").value("WARN_ONLY"))
            .andExpect(jsonPath("$.data.matches[0].confidence").value(60));
    }

    @Test
    void duplicateCheckReturnsNoMatchesForNewCustomerInput() throws Exception {
        mockMvc.perform(post("/api/customers/duplicate-check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "customerName": "不存在的新客户",
                      "parentCustomerId": 2,
                      "contactMobile": "13900001111",
                      "customerShortName": "不存在简称"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.hasStrongDuplicate").value(false))
            .andExpect(jsonPath("$.data.hasWeakDuplicate").value(false))
            .andExpect(jsonPath("$.data.matches.length()").value(0));
    }

    @Test
    void duplicateCheckReturnsReadableErrorWhenRequiredFieldsAreMissing() throws Exception {
        mockMvc.perform(post("/api/customers/duplicate-check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "customerName": "中心城水厂"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.hasStrongDuplicate").value(false))
            .andExpect(jsonPath("$.data.hasWeakDuplicate").value(false))
            .andExpect(jsonPath("$.data.matches[0].duplicateLevel").value("ERROR"))
            .andExpect(jsonPath("$.data.matches[0].message").value("客户名称查重需要提供上级客户ID或唯一上级客户名称"))
            .andExpect(jsonPath("$.data.matches[0].recommendedAction").value("COMPLETE_REQUIRED_FIELDS"));
    }

    @Test
    void duplicateCheckExcludesSelfWhenCustomerIdIsProvided() throws Exception {
        mockMvc.perform(post("/api/customers/duplicate-check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "customerId": 3,
                      "customerName": "中心城水厂",
                      "parentCustomerId": 2,
                      "contactMobile": "13713917218",
                      "customerShortName": "中心城"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.hasStrongDuplicate").value(false))
            .andExpect(jsonPath("$.data.matches.length()").value(0));
    }

    @Test
    void duplicateCheckReturnsReadableErrorWhenExcludedCustomerDoesNotExist() throws Exception {
        mockMvc.perform(post("/api/customers/duplicate-check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "customerId": 999,
                      "contactMobile": "13713917218"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.hasStrongDuplicate").value(false))
            .andExpect(jsonPath("$.data.hasWeakDuplicate").value(false))
            .andExpect(jsonPath("$.data.matches[0].duplicateLevel").value("ERROR"))
            .andExpect(jsonPath("$.data.matches[0].message").value("编辑查重客户不存在: 999"))
            .andExpect(jsonPath("$.data.matches[0].recommendedAction").value("CHECK_CUSTOMER_ID"));
    }

    private void cleanupCreatedActivity() {
        jdbcTemplate.update("DELETE FROM crm_activity_contact_rel WHERE activity_id = ?", CREATED_ACTIVITY_ID);
        jdbcTemplate.update("DELETE FROM crm_activity_record WHERE id = ?", CREATED_ACTIVITY_ID);
    }
}
