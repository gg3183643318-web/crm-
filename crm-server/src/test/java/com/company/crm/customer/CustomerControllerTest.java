package com.company.crm.customer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void customerTreeReturnsRootCustomer() throws Exception {
        mockMvc.perform(get("/api/customers/tree"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.message").value("success"))
            .andExpect(jsonPath("$.data[0].id").value(1))
            .andExpect(jsonPath("$.data[0].customerName").value("龙岗水务集团"))
            .andExpect(jsonPath("$.data[0].nodeType").value("ORGANIZATION"))
            .andExpect(jsonPath("$.data[0].isRealCustomer").value(false))
            .andExpect(jsonPath("$.data[0].contactCount").value(0))
            .andExpect(jsonPath("$.data[0].hasBusinessActivity").value(false))
            .andExpect(jsonPath("$.data[0].latestActivityTime").doesNotExist())
            .andExpect(jsonPath("$.data[0].children[0].customerName").value("龙城水务"));
    }

    @Test
    void customerDetailReturnsCustomerById() throws Exception {
        mockMvc.perform(get("/api/customers/3"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.id").value(3))
            .andExpect(jsonPath("$.data.customerName").value("中心城水厂"))
            .andExpect(jsonPath("$.data.parentCustomerId").value(2))
            .andExpect(jsonPath("$.data.ownerName").value("侯志刚"))
            .andExpect(jsonPath("$.data.wechat").value("中心城水厂客户群"))
            .andExpect(jsonPath("$.data.nodeType").value("CUSTOMER"))
            .andExpect(jsonPath("$.data.isRealCustomer").value(true))
            .andExpect(jsonPath("$.data.contactCount").value(3))
            .andExpect(jsonPath("$.data.hasBusinessActivity").value(true))
            .andExpect(jsonPath("$.data.latestActivityTime").value("2026-06-12 10:30"));
    }

    @Test
    void customerDetailReturnsNotFoundErrorWhenMissing() throws Exception {
        mockMvc.perform(get("/api/customers/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value(404))
            .andExpect(jsonPath("$.message").value("客户不存在: 999"))
            .andExpect(jsonPath("$.data").doesNotExist());
    }
}
