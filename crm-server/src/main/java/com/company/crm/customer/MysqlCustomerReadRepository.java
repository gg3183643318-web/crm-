package com.company.crm.customer;

import java.util.List;
import java.util.Optional;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "crm.customer.repository", havingValue = "mysql", matchIfMissing = true)
public class MysqlCustomerReadRepository implements CustomerReadRepository {

    private final CustomerMapper customerMapper;

    public MysqlCustomerReadRepository(CustomerMapper customerMapper) {
        this.customerMapper = customerMapper;
    }

    @Override
    public List<CustomerDto> findAll() {
        return customerMapper.findVisibleCustomersForTree();
    }

    @Override
    public Optional<CustomerDto> findById(long id) {
        return customerMapper.findById(id);
    }

    @Override
    public List<ContactDto> findContactsByCustomerId(long customerId) {
        return customerMapper.findContactsByCustomerId(customerId);
    }

    @Override
    public List<ActivityRecordDto> findActivityRecordsByCustomerId(long customerId) {
        return customerMapper.findActivityRecordsByCustomerId(customerId);
    }

    @Override
    public List<OpportunityDto> findOpportunitiesByCustomerId(long customerId) {
        return customerMapper.findOpportunitiesByCustomerId(customerId);
    }

    @Override
    public List<TaskDto> findTasksByCustomerId(long customerId) {
        return customerMapper.findTasksByCustomerId(customerId);
    }

    @Override
    public List<ApprovalRequestDto> findApprovalsByCustomerId(long customerId) {
        return customerMapper.findApprovalsByCustomerId(customerId);
    }

    @Override
    public List<CustomerDuplicateMatchDto> findDuplicateByNameAndParent(
        String customerName,
        Long parentCustomerId,
        Long excludedCustomerId
    ) {
        return customerMapper.findDuplicateByNameAndParent(customerName, parentCustomerId, excludedCustomerId);
    }

    @Override
    public List<CustomerDuplicateMatchDto> findDuplicateByContactMobile(String contactMobile, Long excludedCustomerId) {
        return customerMapper.findDuplicateByContactMobile(contactMobile, excludedCustomerId);
    }

    @Override
    public List<CustomerDuplicateMatchDto> findDuplicateByUnifiedSocialCreditCode(
        String unifiedSocialCreditCode,
        Long excludedCustomerId
    ) {
        return customerMapper.findDuplicateByUnifiedSocialCreditCode(unifiedSocialCreditCode, excludedCustomerId);
    }

    @Override
    public List<CustomerDuplicateMatchDto> findDuplicateByShortName(String customerShortName, Long excludedCustomerId) {
        return customerMapper.findDuplicateByShortName(customerShortName, excludedCustomerId);
    }

    @Override
    public List<Long> findParentCustomerIdsByName(String parentCustomerName) {
        return customerMapper.findParentCustomerIdsByName(parentCustomerName);
    }
}
