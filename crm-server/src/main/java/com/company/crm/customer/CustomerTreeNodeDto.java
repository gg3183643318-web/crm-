package com.company.crm.customer;

import java.util.List;

public record CustomerTreeNodeDto(
    long id,
    String customerName,
    String customerShortName,
    String customerType,
    Long parentCustomerId,
    String customerSource,
    String ownerName,
    String status,
    String lastFollowTime,
    String nextFollowTime,
    String createdTime,
    String nodeType,
    boolean isRealCustomer,
    int contactCount,
    boolean hasBusinessActivity,
    String latestActivityTime,
    List<CustomerTreeNodeDto> children
) {
    public static CustomerTreeNodeDto from(CustomerDto customer, List<CustomerTreeNodeDto> children) {
        return new CustomerTreeNodeDto(
            customer.id(),
            customer.customerName(),
            customer.customerShortName(),
            customer.customerType(),
            customer.parentCustomerId(),
            customer.customerSource(),
            customer.ownerName(),
            customer.status(),
            customer.lastFollowTime(),
            customer.nextFollowTime(),
            customer.createdTime(),
            customer.nodeType(),
            customer.isRealCustomer(),
            customer.contactCount(),
            customer.hasBusinessActivity(),
            customer.latestActivityTime(),
            children
        );
    }
}
