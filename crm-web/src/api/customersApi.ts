import type { ActivityRecord, ApprovalRequest, Contact, Customer, CustomerTreeNode, Opportunity, TaskItem } from '../domain/types';
import type { ActivityRecordDto, ApprovalRequestDto, ContactDto, OpportunityDto, TaskDto } from './customerAdapters';
import { createHttpClient, type HttpClientOptions, type QueryParams } from './httpClient';

export interface CustomerTreeQuery extends QueryParams {
  keyword?: string;
  status?: Customer['status'];
  customerType?: Customer['customerType'];
}

export interface ContactQuery extends QueryParams {
  status?: Contact['status'];
}

export interface CustomerActivityQuery extends QueryParams {
  activityType?: ActivityRecord['activityType'];
  startTime?: string;
  endTime?: string;
}

export interface CustomerOpportunityQuery extends QueryParams {
  stage?: Opportunity['stage'];
  status?: Opportunity['status'];
}

export interface CustomerTaskQuery extends QueryParams {
  status?: TaskItem['status'];
  priority?: TaskItem['priority'];
}

export interface CustomerApprovalQuery extends QueryParams {
  status?: ApprovalRequest['status'];
  approvalType?: string;
}

export interface CustomerDuplicateCheckRequest {
  customerId?: number;
  customerName?: string;
  parentCustomerId?: number;
  parentCustomerName?: string;
  contactMobile?: string;
  mobile?: string;
  unifiedSocialCreditCode?: string;
  customerShortName?: string;
}

export interface CustomerDuplicateMatchDto {
  customerId: number;
  customerName: string;
  parentCustomerId?: number;
  parentCustomerName?: string;
  customerShortName?: string;
  ownerName?: string;
  status?: string;
  contactId?: number;
  contactName?: string;
  matchType?: string;
  matchedField?: string;
  matchedValue?: string;
  duplicateLevel?: 'STRONG' | 'WEAK' | 'ERROR' | string;
  matchReasons?: string[];
  recommendedAction?: string;
  confidence?: number;
  message?: string;
}

export interface CustomerDuplicateCheckResponse {
  hasStrongDuplicate: boolean;
  hasWeakDuplicate: boolean;
  matches: CustomerDuplicateMatchDto[];
}

export interface CustomerActivityCreateRequest {
  contactIds?: number[];
  activityType: ActivityRecord['activityType'];
  activityPurpose?: string;
  activityTime: string;
  title?: string;
  content: string;
  customerFeedback?: string;
  followResult?: string;
  nextFollowTime?: string;
  opportunityId?: number;
  creatorId?: number;
}

export function createCustomersApi(options: HttpClientOptions = {}) {
  const client = createHttpClient(options);

  return {
    getCustomerTree(query?: CustomerTreeQuery) {
      return client.get<CustomerTreeNode[]>('/customers/tree', query);
    },

    getCustomer(id: number) {
      return client.get<Customer>(`/customers/${id}`);
    },

    getCustomerContacts(id: number, query?: ContactQuery) {
      return client.get<ContactDto[]>(`/customers/${id}/contacts`, query);
    },

    getCustomerActivities(id: number, query?: CustomerActivityQuery) {
      return client.get<ActivityRecordDto[]>(`/customers/${id}/activities`, query);
    },

    getCustomerOpportunities(id: number, query?: CustomerOpportunityQuery) {
      return client.get<OpportunityDto[]>(`/customers/${id}/opportunities`, query);
    },

    getCustomerTasks(id: number, query?: CustomerTaskQuery) {
      return client.get<TaskDto[]>(`/customers/${id}/tasks`, query);
    },

    getCustomerApprovals(id: number, query?: CustomerApprovalQuery) {
      return client.get<ApprovalRequestDto[]>(`/customers/${id}/approvals`, query);
    },

    checkCustomerDuplicate(request: CustomerDuplicateCheckRequest) {
      return client.post<CustomerDuplicateCheckResponse, CustomerDuplicateCheckRequest>('/customers/duplicate-check', request);
    },

    createCustomerActivity(customerId: number, request: CustomerActivityCreateRequest) {
      return client.post<ActivityRecordDto, CustomerActivityCreateRequest>(`/customers/${customerId}/activities`, request);
    }
  };
}

export const customersApi = createCustomersApi();
