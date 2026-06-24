package com.company.crm.customer;

import java.util.List;

public record ActivityRecordDto(
    long id,
    long customerId,
    Long opportunityId,
    List<Long> contactIds,
    String title,
    String activityType,
    String activityPurpose,
    String activityTime,
    String content,
    String customerFeedback,
    String followResult,
    String nextFollowTime,
    String creatorName
) {
}
