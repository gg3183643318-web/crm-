package com.company.crm.customer;

import com.company.crm.common.id.IdGenerator;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerRelatedResourceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @TestConfiguration
    static class FixedIdGeneratorConfig {

        @Bean
        @Primary
        IdGenerator fixedIdGenerator() {
            return () -> 900001L;
        }
    }

    @Test
    void customerContactsReturnDemoContactsWithWechatAndInfluenceLevel() throws Exception {
        mockMvc.perform(get("/api/customers/3/contacts"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.message").value("success"))
            .andExpect(jsonPath("$.data[0].id").value(101))
            .andExpect(jsonPath("$.data[0].customerId").value(3))
            .andExpect(jsonPath("$.data[0].name").value("徐耀琳"))
            .andExpect(jsonPath("$.data[0].wechat").value("xyl-water"))
            .andExpect(jsonPath("$.data[0].influenceLevel").value("影响人"));
    }

    @Test
    void customerActivitiesReturnDemoActivitiesWithNextFollowTime() throws Exception {
        mockMvc.perform(get("/api/customers/3/activities"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.message").value("success"))
            .andExpect(jsonPath("$.data[0].id").value(301))
            .andExpect(jsonPath("$.data[0].customerId").value(3))
            .andExpect(jsonPath("$.data[0].title").value("拜访中心城水厂，了解加药系统改造计划"))
            .andExpect(jsonPath("$.data[0].nextFollowTime").value("2026-06-30 09:00"));
    }

    @Test
    void createCustomerActivityReturnsCreatedActivityWithGeneratedId() throws Exception {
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
            .andExpect(jsonPath("$.message").value("success"))
            .andExpect(jsonPath("$.data.id").value(900001))
            .andExpect(jsonPath("$.data.customerId").value(3))
            .andExpect(jsonPath("$.data.opportunityId").value(201))
            .andExpect(jsonPath("$.data.contactIds[0]").value(101))
            .andExpect(jsonPath("$.data.contactIds[1]").value(103))
            .andExpect(jsonPath("$.data.activityType").value("拜访"))
            .andExpect(jsonPath("$.data.activityTime").value("2026-06-23 09:30"))
            .andExpect(jsonPath("$.data.title").value("新增中心城水厂现场拜访"))
            .andExpect(jsonPath("$.data.content").value("补充现场设备参数和预算范围。"))
            .andExpect(jsonPath("$.data.nextFollowTime").value("2026-06-30 09:00"))
            .andExpect(jsonPath("$.data.creatorName").value("侯志刚"));
    }

    @Test
    void createCustomerActivityReturnsBadRequestForInvalidActivityType() throws Exception {
        assertCreateActivityBadRequest("""
            {
              "activityType": "短信",
              "activityTime": "2026-06-23 09:30",
              "title": "非法类型",
              "content": "非法类型"
            }
            """, "活动类型无效: 短信");
    }

    @Test
    void createCustomerActivityReturnsBadRequestWhenActivityTimeIsMissing() throws Exception {
        assertCreateActivityBadRequest("""
            {
              "activityType": "拜访",
              "title": "缺少活动时间",
              "content": "缺少活动时间"
            }
            """, "活动时间不能为空");
    }

    @Test
    void createCustomerActivityReturnsBadRequestWhenTitleAndContentAreBlank() throws Exception {
        assertCreateActivityBadRequest("""
            {
              "activityType": "拜访",
              "activityTime": "2026-06-23 09:30",
              "title": " ",
              "content": ""
            }
            """, "标题或内容至少填写一个");
    }

    @Test
    void createCustomerActivityReturnsBadRequestWhenContactDoesNotBelongToCustomer() throws Exception {
        assertCreateActivityBadRequest("""
            {
              "contactIds": [101, 999],
              "activityType": "拜访",
              "activityTime": "2026-06-23 09:30",
              "title": "联系人不属于客户",
              "content": "联系人不属于客户"
            }
            """, "联系人不属于当前客户: [999]");
    }

    @Test
    void createCustomerActivityReturnsBadRequestWhenOpportunityDoesNotBelongToCustomer() throws Exception {
        assertCreateActivityBadRequest("""
            {
              "activityType": "拜访",
              "activityTime": "2026-06-23 09:30",
              "title": "机会不属于客户",
              "content": "机会不属于客户",
              "opportunityId": 999
            }
            """, "销售机会不属于当前客户: 999");
    }

    @Test
    void createCustomerActivityReturnsNotFoundWhenCustomerDoesNotExist() throws Exception {
        mockMvc.perform(post("/api/customers/999/activities")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "activityType": "拜访",
                      "activityTime": "2026-06-23 09:30",
                      "title": "客户不存在",
                      "content": "客户不存在"
                    }
                    """))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value(404))
            .andExpect(jsonPath("$.message").value("客户不存在: 999"))
            .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void customerOpportunitiesReturnDemoOpportunitiesWithNextAction() throws Exception {
        mockMvc.perform(get("/api/customers/3/opportunities"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.message").value("success"))
            .andExpect(jsonPath("$.data[0].id").value(201))
            .andExpect(jsonPath("$.data[0].customerId").value(3))
            .andExpect(jsonPath("$.data[0].opportunityName").value("中心城水厂加药系统改造项目"))
            .andExpect(jsonPath("$.data[0].nextAction").value("补充现场设备参数和预算范围"));
    }

    @Test
    void customerTasksReturnDemoTasksWithPriorityAndNextAction() throws Exception {
        mockMvc.perform(get("/api/customers/3/tasks"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.message").value("success"))
            .andExpect(jsonPath("$.data[0].id").value(401))
            .andExpect(jsonPath("$.data[0].customerId").value(3))
            .andExpect(jsonPath("$.data[0].opportunityId").value(201))
            .andExpect(jsonPath("$.data[0].taskTitle").value("本周补充中心城水厂改造需求"))
            .andExpect(jsonPath("$.data[0].priority").value("紧急"))
            .andExpect(jsonPath("$.data[0].nextAction").value("补充预算范围和现场设备参数"));
    }

    @Test
    void customerApprovalsReturnDemoApprovalsWithApplyTimeAndStatus() throws Exception {
        mockMvc.perform(get("/api/customers/3/approvals"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.message").value("success"))
            .andExpect(jsonPath("$.data[0].id").value(504))
            .andExpect(jsonPath("$.data[0].customerId").value(3))
            .andExpect(jsonPath("$.data[0].approvalType").value("客户折扣申请"))
            .andExpect(jsonPath("$.data[0].applyTime").value("2026-06-22 10:15"))
            .andExpect(jsonPath("$.data[0].status").value("待审批"));
    }

    @Test
    void customerSubResourcesReturnNotFoundErrorWhenCustomerIsMissing() throws Exception {
        assertCustomerNotFound("/api/customers/999/contacts");
        assertCustomerNotFound("/api/customers/999/activities");
        assertCustomerNotFound("/api/customers/999/opportunities");
        assertCustomerNotFound("/api/customers/999/tasks");
        assertCustomerNotFound("/api/customers/999/approvals");
    }

    private void assertCustomerNotFound(String path) throws Exception {
        mockMvc.perform(get(path))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value(404))
            .andExpect(jsonPath("$.message").value("客户不存在: 999"))
            .andExpect(jsonPath("$.data").doesNotExist());
    }

    private void assertCreateActivityBadRequest(String requestBody, String message) throws Exception {
        mockMvc.perform(post("/api/customers/3/activities")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value(400))
            .andExpect(jsonPath("$.message").value(message))
            .andExpect(jsonPath("$.data").doesNotExist());
    }
}
