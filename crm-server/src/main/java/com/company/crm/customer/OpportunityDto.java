package com.company.crm.customer;

import java.math.BigDecimal;

public record OpportunityDto(
    long id,
    long customerId,
    String opportunityName,
    String ownerName,
    BigDecimal amount,
    String expectedCloseDate,
    String stage,
    int winRate,
    String status,
    String opportunitySource,
    String nextAction,
    String latestActivityTime
) {
}
