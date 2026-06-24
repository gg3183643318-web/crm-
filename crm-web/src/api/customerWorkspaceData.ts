import type {
  ActivityRecord,
  ApprovalRequest,
  Contact,
  Customer,
  CustomerTreeNode,
  Opportunity,
  TaskItem
} from '../domain/types';
import {
  adaptActivityRecordDto,
  adaptApprovalRequestDto,
  adaptContactDto,
  adaptCustomerDto,
  adaptCustomerTreeDto,
  adaptOpportunityDto,
  adaptTaskDto,
  type ActivityRecordDto,
  type ApprovalRequestDto,
  type ContactDto,
  type CustomerDto,
  type CustomerTreeNodeDto,
  type OpportunityDto,
  type TaskDto
} from './customerAdapters';
import { customersApi } from './customersApi';

export interface CustomerWorkspaceApiClient {
  getCustomerTree(): Promise<CustomerTreeNodeDto[]>;
  getCustomer(id: number): Promise<CustomerDto>;
  getCustomerContacts(id: number): Promise<ContactDto[]>;
  getCustomerActivities(id: number): Promise<ActivityRecordDto[]>;
  getCustomerOpportunities(id: number): Promise<OpportunityDto[]>;
  getCustomerTasks(id: number): Promise<TaskDto[]>;
  getCustomerApprovals(id: number): Promise<ApprovalRequestDto[]>;
}

export interface CustomerWorkspaceData {
  customerTree: CustomerTreeNode[];
  customer: Customer;
  contacts: Contact[];
  activities: ActivityRecord[];
  opportunities: Opportunity[];
  tasks: TaskItem[];
  approvals: ApprovalRequest[];
}

export interface LoadCustomerWorkspaceDataOptions {
  api?: CustomerWorkspaceApiClient;
}

export async function loadCustomerWorkspaceData(
  customerId: number,
  options: LoadCustomerWorkspaceDataOptions = {}
): Promise<CustomerWorkspaceData> {
  const api = options.api ?? customersApi;
  const [customerTreeDtos, customerDto, contactDtos, activityDtos, opportunityDtos, taskDtos, approvalDtos] =
    await Promise.all([
      api.getCustomerTree(),
      api.getCustomer(customerId),
      api.getCustomerContacts(customerId),
      api.getCustomerActivities(customerId),
      api.getCustomerOpportunities(customerId),
      api.getCustomerTasks(customerId),
      api.getCustomerApprovals(customerId)
    ]);

  return {
    customerTree: adaptCustomerTreeDto(customerTreeDtos),
    customer: adaptCustomerDto(customerDto),
    contacts: contactDtos.map(adaptContactDto),
    activities: activityDtos.map(adaptActivityRecordDto),
    opportunities: opportunityDtos.map(adaptOpportunityDto),
    tasks: taskDtos.map(adaptTaskDto),
    approvals: approvalDtos.map(adaptApprovalRequestDto)
  };
}
