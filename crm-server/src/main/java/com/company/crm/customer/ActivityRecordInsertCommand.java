package com.company.crm.customer;

import java.time.LocalDateTime;
import java.util.List;

public record ActivityRecordInsertCommand(
    long id,
    long customerId,
    Long opportunityId,
    Long taskId,
    List<Long> contactIds,
    String title,
    String activityType,
    String activityPurpose,
    LocalDateTime activityTime,
    String content,
    String customerFeedback,
    String followResult,
    LocalDateTime nextFollowTime,
    String locationText,
    long creatorId
) {
}
