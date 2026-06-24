package com.company.crm.contact;

public record ContactListItemDto(
    long contactId,
    String name,
    String mobile,
    String wechat,
    String title,
    String role,
    String influenceLevel,
    boolean isPrimary,
    long customerId,
    String customerName,
    String customerType,
    String ownerName,
    String latestActivityTime,
    String latestActivityTitle
) {
}
