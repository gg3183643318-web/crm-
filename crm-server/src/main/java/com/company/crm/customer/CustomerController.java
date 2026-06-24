package com.company.crm.customer;

import com.company.crm.common.response.ApiResponse;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/tree")
    public ApiResponse<List<CustomerTreeNodeDto>> tree() {
        return ApiResponse.success(customerService.getCustomerTree());
    }

    @GetMapping("/{id}")
    public ApiResponse<CustomerDto> detail(@PathVariable long id) {
        return ApiResponse.success(customerService.getCustomer(id));
    }

    @GetMapping("/{id}/contacts")
    public ApiResponse<List<ContactDto>> contacts(@PathVariable long id) {
        return ApiResponse.success(customerService.getContacts(id));
    }

    @GetMapping("/{id}/activities")
    public ApiResponse<List<ActivityRecordDto>> activities(@PathVariable long id) {
        return ApiResponse.success(customerService.getActivityRecords(id));
    }

    @PostMapping("/{id}/activities")
    public ApiResponse<ActivityRecordDto> createActivity(
        @PathVariable long id,
        @RequestBody(required = false) ActivityRecordCreateRequest request
    ) {
        return ApiResponse.success(customerService.createActivityRecord(id, request));
    }

    @GetMapping("/{id}/opportunities")
    public ApiResponse<List<OpportunityDto>> opportunities(@PathVariable long id) {
        return ApiResponse.success(customerService.getOpportunities(id));
    }

    @GetMapping("/{id}/tasks")
    public ApiResponse<List<TaskDto>> tasks(@PathVariable long id) {
        return ApiResponse.success(customerService.getTasks(id));
    }

    @GetMapping("/{id}/approvals")
    public ApiResponse<List<ApprovalRequestDto>> approvals(@PathVariable long id) {
        return ApiResponse.success(customerService.getApprovals(id));
    }

    @PostMapping("/duplicate-check")
    public ApiResponse<CustomerDuplicateCheckResponse> duplicateCheck(
        @RequestBody(required = false) CustomerDuplicateCheckRequest request
    ) {
        return ApiResponse.success(customerService.duplicateCheck(request));
    }
}
