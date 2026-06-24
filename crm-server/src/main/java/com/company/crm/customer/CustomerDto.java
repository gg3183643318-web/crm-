package com.company.crm.customer;

public record CustomerDto(
    long id,
    String customerName,
    String customerShortName,
    String customerType,
    Long parentCustomerId,
    String unifiedSocialCreditCode,
    String phone,
    String industry,
    String province,
    String city,
    String district,
    String address,
    String customerLevel,
    String customerSource,
    String wechat,
    String ownerName,
    String status,
    String lastFollowTime,
    String nextFollowTime,
    String createdTime,
    String remark,
    String nodeType,
    boolean isRealCustomer,
    int contactCount,
    boolean hasBusinessActivity,
    String latestActivityTime
) {
}
