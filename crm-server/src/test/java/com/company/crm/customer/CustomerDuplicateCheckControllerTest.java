package com.company.crm.customer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerDuplicateCheckControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void duplicateCheckReturnsStrongNameParentMatchFromDemoRepository() throws Exception {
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
            .andExpect(jsonPath("$.message").value("success"))
            .andExpect(jsonPath("$.data.hasStrongDuplicate").value(true))
            .andExpect(jsonPath("$.data.hasWeakDuplicate").value(false))
            .andExpect(jsonPath("$.data.matches[0].customerId").value(3))
            .andExpect(jsonPath("$.data.matches[0].customerName").value("中心城水厂"))
            .andExpect(jsonPath("$.data.matches[0].parentCustomerName").value("龙城水务"))
            .andExpect(jsonPath("$.data.matches[0].ownerName").value("侯志刚"))
            .andExpect(jsonPath("$.data.matches[0].status").value("正常"))
            .andExpect(jsonPath("$.data.matches[0].duplicateLevel").value("STRONG"))
            .andExpect(jsonPath("$.data.matches[0].matchReasons[0]").value("客户名称与上级客户重复"))
            .andExpect(jsonPath("$.data.matches[0].recommendedAction").value("BLOCK_OR_MANAGER_OVERRIDE"))
            .andExpect(jsonPath("$.data.matches[0].confidence").value(100));
    }

    @Test
    void duplicateCheckReturnsReadableErrorWhenNoCriteriaProvided() throws Exception {
        mockMvc.perform(post("/api/customers/duplicate-check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.hasStrongDuplicate").value(false))
            .andExpect(jsonPath("$.data.hasWeakDuplicate").value(false))
            .andExpect(jsonPath("$.data.matches[0].duplicateLevel").value("ERROR"))
            .andExpect(jsonPath("$.data.matches[0].message").value("请至少提供客户名称+上级客户、联系人手机号、统一社会信用代码或客户简称之一"))
            .andExpect(jsonPath("$.data.matches[0].recommendedAction").value("COMPLETE_REQUIRED_FIELDS"));
    }
}
