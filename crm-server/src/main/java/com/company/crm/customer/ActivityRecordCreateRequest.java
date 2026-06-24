package com.company.crm.customer;

import java.util.List;

public record ActivityRecordCreateRequest(
    Long customerId,
    List<Long> contactIds,
    String activityType,
    String activityPurpose,
    String activityTime,
    String title,
    String content,
    String customerFeedback,
    String followResult,
    String nextFollowTime,
    Long opportunityId,
    Long taskId,
    String locationText,
    Long creatorId
) {
}
