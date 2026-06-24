package com.company.crm.customer;

import java.util.List;
import java.util.Optional;

public interface CustomerReadRepository {

    List<CustomerDto> findAll();

    Optional<CustomerDto> findById(long id);

    List<ContactDto> findContactsByCustomerId(long customerId);

    List<ActivityRecordDto> findActivityRecordsByCustomerId(long customerId);

    List<OpportunityDto> findOpportunitiesByCustomerId(long customerId);

    List<TaskDto> findTasksByCustomerId(long customerId);

    List<ApprovalRequestDto> findApprovalsByCustomerId(long customerId);

    List<CustomerDuplicateMatchDto> findDuplicateByNameAndParent(
        String customerName,
        Long parentCustomerId,
        Long excludedCustomerId
    );

    List<CustomerDuplicateMatchDto> findDuplicateByContactMobile(String contactMobile, Long excludedCustomerId);

    List<CustomerDuplicateMatchDto> findDuplicateByUnifiedSocialCreditCode(
        String unifiedSocialCreditCode,
        Long excludedCustomerId
    );

    List<CustomerDuplicateMatchDto> findDuplicateByShortName(String customerShortName, Long excludedCustomerId);

    List<Long> findParentCustomerIdsByName(String parentCustomerName);
}
