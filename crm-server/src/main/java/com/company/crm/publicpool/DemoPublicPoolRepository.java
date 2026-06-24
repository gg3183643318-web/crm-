package com.company.crm.publicpool;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "crm.customer.repository", havingValue = "demo")
public class DemoPublicPoolRepository implements PublicPoolRepository {

    @Override
    public List<PublicPoolCustomerDto> findCurrentPublicPoolCustomers() {
        return List.of(new PublicPoolCustomerDto(
            5L,
            "横岗水司",
            "水司",
            "C",
            "Excel导入",
            null,
            "公海",
            "2026-05-11 17:29",
            "Excel导入后暂未分配负责人",
            "2026-06-01 09:30",
            "销售主管",
            501L,
            "待审批"
        ));
    }
}
