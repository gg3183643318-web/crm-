package com.company.crm.customer;

public record ApprovalRequestDto(
    long id,
    long customerId,
    String applicantName,
    String approvalType,
    String reason,
    String status,
    String applyTime,
    String approverName,
    String remark
) {
}
