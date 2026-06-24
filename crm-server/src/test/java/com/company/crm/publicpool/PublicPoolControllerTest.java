package com.company.crm.publicpool;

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
class PublicPoolControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void publicPoolCustomersReturnWrappedDemoRows() throws Exception {
        mockMvc.perform(get("/api/public-pool/customers"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.message").value("success"))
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
}
