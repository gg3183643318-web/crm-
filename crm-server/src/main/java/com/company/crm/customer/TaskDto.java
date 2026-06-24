package com.company.crm.customer;

public record TaskDto(
    long id,
    long customerId,
    Long opportunityId,
    String taskTitle,
    String taskType,
    String assignerName,
    String executorName,
    String dueTime,
    String status,
    String priority,
    String taskContent,
    String nextAction
) {
}
