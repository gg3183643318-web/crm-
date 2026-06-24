package com.company.crm.customer;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "crm.customer.repository", havingValue = "mysql", matchIfMissing = true)
public class MysqlActivityRecordRepository implements ActivityRecordRepository {

    private final CustomerMapper customerMapper;

    public MysqlActivityRecordRepository(CustomerMapper customerMapper) {
        this.customerMapper = customerMapper;
    }

    @Override
    public boolean isEnabledActivityType(String activityType) {
        return customerMapper.isEnabledActivityType(activityType);
    }

    @Override
    public java.util.List<Long> findContactIdsByCustomerId(long customerId, java.util.List<Long> contactIds) {
        return customerMapper.findExistingContactIdsByCustomerId(customerId, contactIds);
    }

    @Override
    public boolean opportunityBelongsToCustomer(long customerId, long opportunityId) {
        return customerMapper.opportunityBelongsToCustomer(customerId, opportunityId);
    }

    @Override
    public boolean taskBelongsToCustomer(long customerId, long taskId) {
        return customerMapper.taskBelongsToCustomer(customerId, taskId);
    }

    @Override
    public boolean userExists(long userId) {
        return customerMapper.userExists(userId);
    }

    @Override
    public ActivityRecordDto create(ActivityRecordInsertCommand command) {
        customerMapper.insertActivity(command);
        customerMapper.insertActivityContacts(command.id(), command.contactIds());
        return customerMapper.findActivityRecordById(command.id())
            .orElseThrow(() -> new IllegalStateException("活动记录创建后查询失败: " + command.id()));
    }
}
