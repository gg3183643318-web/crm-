package com.company.crm.publicpool;

public record PublicPoolCustomerDto(
    long customerId,
    String customerName,
    String customerType,
    String customerLevel,
    String customerSource,
    String ownerName,
    String status,
    String lastFollowTime,
    String enterReason,
    String enterTime,
    String enterByName,
    Long approvalId,
    String approvalStatus
) {
}
