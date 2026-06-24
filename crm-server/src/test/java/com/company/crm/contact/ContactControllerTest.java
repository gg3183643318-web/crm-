package com.company.crm.contact;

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
class ContactControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contactsReturnWrappedDemoRowsForTopLevelModule() throws Exception {
        mockMvc.perform(get("/api/contacts"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.message").value("success"))
            .andExpect(jsonPath("$.data.length()").value(3))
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
            .andExpect(jsonPath("$.data[1].wechat").value("xyl-water"))
            .andExpect(jsonPath("$.data[1].latestActivityTime").value("2026-06-07 21:49"))
            .andExpect(jsonPath("$.data[2].contactId").value(102))
            .andExpect(jsonPath("$.data[2].latestActivityTime").value("2026-06-12 10:30"));
    }

    @Test
    void contactsFilterByCustomerId() throws Exception {
        mockMvc.perform(get("/api/contacts").param("customerId", "999"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.message").value("success"))
            .andExpect(jsonPath("$.data.length()").value(0));
    }

    @Test
    void contactsFilterByKeyword() throws Exception {
        mockMvc.perform(get("/api/contacts").param("keyword", "徐耀琳"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.message").value("success"))
            .andExpect(jsonPath("$.data.length()").value(1))
            .andExpect(jsonPath("$.data[0].contactId").value(101))
            .andExpect(jsonPath("$.data[0].name").value("徐耀琳"))
            .andExpect(jsonPath("$.data[0].customerId").value(3));
    }
}
