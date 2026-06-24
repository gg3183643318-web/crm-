package com.company.crm.customer;

public record CustomerDuplicateCheckRequest(
    Long customerId,
    String customerName,
    Long parentCustomerId,
    String parentCustomerName,
    String contactMobile,
    String mobile,
    String unifiedSocialCreditCode,
    String customerShortName
) {
}
