package com.company.crm.customer;

public record ContactDto(
    long id,
    long customerId,
    String name,
    String mobile,
    String phone,
    String wechat,
    String departmentName,
    String position,
    String contactRole,
    String influenceLevel,
    boolean isPrimary,
    String status
) {
}
