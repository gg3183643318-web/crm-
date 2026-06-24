package com.company.crm.customer;

import java.util.List;

public interface ActivityRecordRepository {

    boolean isEnabledActivityType(String activityType);

    List<Long> findContactIdsByCustomerId(long customerId, List<Long> contactIds);

    boolean opportunityBelongsToCustomer(long customerId, long opportunityId);

    boolean taskBelongsToCustomer(long customerId, long taskId);

    boolean userExists(long userId);

    ActivityRecordDto create(ActivityRecordInsertCommand command);
}
