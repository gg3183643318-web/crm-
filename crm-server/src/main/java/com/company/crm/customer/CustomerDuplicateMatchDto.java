package com.company.crm.customer;

import java.util.List;

public record CustomerDuplicateMatchDto(
    String matchType,
    String duplicateLevel,
    String message,
    Long customerId,
    String customerName,
    Long parentCustomerId,
    String parentCustomerName,
    String customerShortName,
    String matchedField,
    String matchedValue,
    Long contactId,
    String contactName,
    String ownerName,
    String status,
    List<String> matchReasons,
    String recommendedAction,
    int confidence
) {

    public static CustomerDuplicateMatchDto error(String message, String recommendedAction) {
        return new CustomerDuplicateMatchDto(
            "VALIDATION",
            "ERROR",
            message,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            List.of(message),
            recommendedAction,
            0
        );
    }

    public CustomerDuplicateMatchDto withReason(String reason, String recommendedAction, int confidence) {
        return new CustomerDuplicateMatchDto(
            matchType,
            duplicateLevel,
            message,
            customerId,
            customerName,
            parentCustomerId,
            parentCustomerName,
            customerShortName,
            matchedField,
            matchedValue,
            contactId,
            contactName,
            ownerName,
            status,
            List.of(reason),
            recommendedAction,
            confidence
        );
    }
}
