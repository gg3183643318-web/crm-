package com.company.crm.customer;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "crm.customer.repository", havingValue = "demo")
public class DemoActivityRecordRepository implements ActivityRecordRepository {

    private static final List<String> ENABLED_ACTIVITY_TYPES = List.of("拜访", "电话", "微信", "会议", "来电", "其他");

    private final DemoCustomerRepository demoCustomerRepository;

    public DemoActivityRecordRepository(DemoCustomerRepository demoCustomerRepository) {
        this.demoCustomerRepository = demoCustomerRepository;
    }

    @Override
    public boolean isEnabledActivityType(String activityType) {
        return ENABLED_ACTIVITY_TYPES.contains(activityType);
    }

    @Override
    public List<Long> findContactIdsByCustomerId(long customerId, List<Long> contactIds) {
        return demoCustomerRepository.findContactsByCustomerId(customerId).stream()
            .map(ContactDto::id)
            .filter(contactIds::contains)
            .toList();
    }

    @Override
    public boolean opportunityBelongsToCustomer(long customerId, long opportunityId) {
        return demoCustomerRepository.findOpportunitiesByCustomerId(customerId).stream()
            .anyMatch(opportunity -> opportunity.id() == opportunityId);
    }

    @Override
    public boolean taskBelongsToCustomer(long customerId, long taskId) {
        return demoCustomerRepository.findTasksByCustomerId(customerId).stream()
            .anyMatch(task -> task.id() == taskId);
    }

    @Override
    public boolean userExists(long userId) {
        return userId >= 1 && userId <= 5;
    }

    @Override
    public ActivityRecordDto create(ActivityRecordInsertCommand command) {
        return new ActivityRecordDto(
            command.id(),
            command.customerId(),
            command.opportunityId(),
            command.contactIds(),
            command.title(),
            command.activityType(),
            command.activityPurpose(),
            CustomerService.formatMinute(command.activityTime()),
            command.content(),
            command.customerFeedback(),
            command.followResult(),
            CustomerService.formatMinute(command.nextFollowTime()),
            creatorName(command.creatorId())
        );
    }

    private String creatorName(long creatorId) {
        return switch ((int) creatorId) {
            case 1 -> "老板";
            case 2 -> "销售主管";
            case 3 -> "侯志刚";
            case 4 -> "肖又兵";
            case 5 -> "李敏";
            default -> null;
        };
    }
}
