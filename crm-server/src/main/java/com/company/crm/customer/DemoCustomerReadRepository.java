package com.company.crm.customer;

import java.util.List;
import java.util.Optional;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "crm.customer.repository", havingValue = "demo")
public class DemoCustomerReadRepository implements CustomerReadRepository {

    private final DemoCustomerRepository demoCustomerRepository;

    public DemoCustomerReadRepository(DemoCustomerRepository demoCustomerRepository) {
        this.demoCustomerRepository = demoCustomerRepository;
    }

    @Override
    public List<CustomerDto> findAll() {
        return demoCustomerRepository.findAll();
    }

    @Override
    public Optional<CustomerDto> findById(long id) {
        return demoCustomerRepository.findById(id);
    }

    @Override
    public List<ContactDto> findContactsByCustomerId(long customerId) {
        return demoCustomerRepository.findContactsByCustomerId(customerId);
    }

    @Override
    public List<ActivityRecordDto> findActivityRecordsByCustomerId(long customerId) {
        return demoCustomerRepository.findActivityRecordsByCustomerId(customerId);
    }

    @Override
    public List<OpportunityDto> findOpportunitiesByCustomerId(long customerId) {
        return demoCustomerRepository.findOpportunitiesByCustomerId(customerId);
    }

    @Override
    public List<TaskDto> findTasksByCustomerId(long customerId) {
        return demoCustomerRepository.findTasksByCustomerId(customerId);
    }

    @Override
    public List<ApprovalRequestDto> findApprovalsByCustomerId(long customerId) {
        return demoCustomerRepository.findApprovalsByCustomerId(customerId);
    }

    @Override
    public List<CustomerDuplicateMatchDto> findDuplicateByNameAndParent(
        String customerName,
        Long parentCustomerId,
        Long excludedCustomerId
    ) {
        return demoCustomerRepository.findDuplicateByNameAndParent(customerName, parentCustomerId, excludedCustomerId);
    }

    @Override
    public List<CustomerDuplicateMatchDto> findDuplicateByContactMobile(String contactMobile, Long excludedCustomerId) {
        return demoCustomerRepository.findDuplicateByContactMobile(contactMobile, excludedCustomerId);
    }

    @Override
    public List<CustomerDuplicateMatchDto> findDuplicateByUnifiedSocialCreditCode(
        String unifiedSocialCreditCode,
        Long excludedCustomerId
    ) {
        return demoCustomerRepository.findDuplicateByUnifiedSocialCreditCode(unifiedSocialCreditCode, excludedCustomerId);
    }

    @Override
    public List<CustomerDuplicateMatchDto> findDuplicateByShortName(String customerShortName, Long excludedCustomerId) {
        return demoCustomerRepository.findDuplicateByShortName(customerShortName, excludedCustomerId);
    }

    @Override
    public List<Long> findParentCustomerIdsByName(String parentCustomerName) {
        return demoCustomerRepository.findParentCustomerIdsByName(parentCustomerName);
    }
}
