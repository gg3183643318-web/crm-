package com.company.crm.customer;

import java.util.List;

public record CustomerDuplicateCheckResponse(
    boolean hasStrongDuplicate,
    boolean hasWeakDuplicate,
    List<CustomerDuplicateMatchDto> matches
) {
}
