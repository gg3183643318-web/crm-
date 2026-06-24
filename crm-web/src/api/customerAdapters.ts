import type {
  ActivityRecord,
  ActivityType,
  ApprovalRequest,
  ApprovalStatus,
  Contact,
  Customer,
  CustomerSource,
  CustomerStatus,
  CustomerTreeNode,
  CustomerType,
  Opportunity,
  OpportunityStage,
  OpportunityStatus,
  TaskItem,
  TaskPriority,
  TaskStatus
} from '../domain/types';
import type { ApiEnvelope } from './httpClient';

export interface CustomerDto {
  id: number;
  customerName: string;
  customerShortName?: string;
  customerType: string;
  parentCustomerId?: number;
  unifiedSocialCreditCode?: string;
  phone?: string;
  wechat?: string;
  wechatInfo?: CustomerWechatInfoDto | string;
  companyWechat?: string;
  enterpriseWechat?: string;
  customerGroupWechat?: string;
  officialAccount?: string;
  industry?: string;
  province?: string;
  city?: string;
  district?: string;
  address?: string;
  customerLevel?: string;
  customerSource: string;
  ownerName?: string;
  status: string;
  lastFollowTime?: string;
  nextFollowTime?: string;
  createdTime?: string;
  remark?: string;
}

export interface CustomerWechatInfoDto {
  companyWechat?: string;
  enterpriseWechat?: string;
  customerGroupWechat?: string;
  officialAccount?: string;
}

export interface CustomerTreeNodeDto extends CustomerDto {
  children?: CustomerTreeNodeDto[];
}

export interface ContactDto {
  id: number;
  customerId: number;
  name: string;
  mobile?: string;
  phone?: string;
  wechat?: string;
  departmentName?: string;
  position?: string;
  contactRole?: string;
  influenceLevel?: string;
  isPrimary: boolean;
  status: string;
}

export interface ActivityRecordDto {
  id: number;
  customerId: number;
  opportunityId?: number;
  contactIds: number[];
  title: string;
  activityType: string;
  activityPurpose?: string;
  activityTime: string;
  content: string;
  customerFeedback?: string;
  followResult?: string;
  nextFollowTime?: string;
  creatorName: string;
}

export interface OpportunityDto {
  id: number;
  customerId: number;
  opportunityName: string;
  ownerName: string;
  amount?: number;
  expectedCloseDate?: string;
  stage: string;
  winRate: number;
  status: string;
  opportunitySource?: string;
  nextAction?: string;
  latestActivityTime?: string;
}

export interface TaskDto {
  id: number;
  customerId: number;
  opportunityId?: number;
  taskTitle: string;
  taskType: string;
  assignerName: string;
  executorName: string;
  dueTime?: string;
  status: string;
  taskContent?: string;
  nextAction?: string;
  priority?: string;
}

export interface ApprovalRequestDto {
  id: number;
  customerId: number;
  applicantName: string;
  approvalType: string;
  reason?: string;
  status: string;
  applyTime?: string;
  approverName?: string;
  remark?: string;
}

export function unwrapApiResponseData<T>(response: ApiEnvelope<T>): T {
  return response.data;
}

export function adaptCustomerDto(dto: CustomerDto): Customer {
  const wechatFields = normalizeCustomerWechatFields(dto);

  return {
    id: dto.id,
    customerName: dto.customerName,
    customerShortName: dto.customerShortName,
    customerType: dto.customerType as CustomerType,
    parentCustomerId: dto.parentCustomerId,
    unifiedSocialCreditCode: dto.unifiedSocialCreditCode,
    phone: dto.phone,
    companyWechat: wechatFields.companyWechat,
    enterpriseWechat: wechatFields.enterpriseWechat,
    customerGroupWechat: wechatFields.customerGroupWechat,
    officialAccount: wechatFields.officialAccount,
    industry: dto.industry,
    province: dto.province,
    city: dto.city,
    district: dto.district,
    address: dto.address,
    customerLevel: dto.customerLevel,
    customerSource: dto.customerSource as CustomerSource,
    ownerName: dto.ownerName,
    status: dto.status as CustomerStatus,
    lastFollowTime: dto.lastFollowTime,
    nextFollowTime: dto.nextFollowTime,
    createdTime: dto.createdTime,
    remark: dto.remark
  };
}

function normalizeCustomerWechatFields(dto: CustomerDto): CustomerWechatInfoDto {
  const wechatInfo = parseCustomerWechatInfo(dto.wechatInfo);

  return {
    companyWechat: dto.companyWechat ?? wechatInfo.companyWechat,
    enterpriseWechat: dto.enterpriseWechat ?? wechatInfo.enterpriseWechat,
    customerGroupWechat: dto.customerGroupWechat ?? wechatInfo.customerGroupWechat ?? dto.wechat,
    officialAccount: dto.officialAccount ?? wechatInfo.officialAccount
  };
}

function parseCustomerWechatInfo(wechatInfo?: CustomerWechatInfoDto | string): CustomerWechatInfoDto {
  if (!wechatInfo) return {};

  if (typeof wechatInfo === 'string') {
    try {
      const parsed: unknown = JSON.parse(wechatInfo);
      return isCustomerWechatInfo(parsed) ? parsed : {};
    } catch {
      return {};
    }
  }

  return isCustomerWechatInfo(wechatInfo) ? wechatInfo : {};
}

function isCustomerWechatInfo(value: unknown): value is CustomerWechatInfoDto {
  return Boolean(value) && typeof value === 'object' && !Array.isArray(value);
}

export function adaptCustomerTreeDto(dtos: CustomerTreeNodeDto[]): CustomerTreeNode[] {
  return dtos.map(adaptCustomerTreeNodeDto);
}

function adaptCustomerTreeNodeDto(dto: CustomerTreeNodeDto): CustomerTreeNode {
  return {
    ...adaptCustomerDto(dto),
    children: adaptCustomerTreeDto(dto.children ?? [])
  };
}

export function adaptContactDto(dto: ContactDto): Contact {
  return {
    id: dto.id,
    customerId: dto.customerId,
    name: dto.name,
    mobile: dto.mobile,
    phone: dto.phone,
    wechat: dto.wechat,
    departmentName: dto.departmentName,
    position: dto.position,
    contactRole: dto.contactRole,
    influenceLevel: dto.influenceLevel as Contact['influenceLevel'],
    isPrimary: dto.isPrimary,
    status: dto.status as Contact['status']
  };
}

export function adaptActivityRecordDto(dto: ActivityRecordDto): ActivityRecord {
  return {
    id: dto.id,
    customerId: dto.customerId,
    opportunityId: dto.opportunityId,
    contactIds: dto.contactIds,
    title: dto.title,
    activityType: dto.activityType as ActivityType,
    activityPurpose: dto.activityPurpose,
    activityTime: dto.activityTime,
    content: dto.content,
    customerFeedback: dto.customerFeedback,
    followResult: dto.followResult,
    nextFollowTime: dto.nextFollowTime,
    creatorName: dto.creatorName
  };
}

export function adaptOpportunityDto(dto: OpportunityDto): Opportunity {
  return {
    id: dto.id,
    customerId: dto.customerId,
    opportunityName: dto.opportunityName,
    ownerName: dto.ownerName,
    amount: dto.amount,
    expectedCloseDate: dto.expectedCloseDate,
    stage: dto.stage as OpportunityStage,
    winRate: dto.winRate,
    status: dto.status as OpportunityStatus,
    opportunitySource: dto.opportunitySource,
    nextAction: dto.nextAction,
    latestActivityTime: dto.latestActivityTime
  };
}

export function adaptTaskDto(dto: TaskDto): TaskItem {
  return {
    id: dto.id,
    customerId: dto.customerId,
    opportunityId: dto.opportunityId,
    taskTitle: dto.taskTitle,
    taskType: dto.taskType,
    assignerName: dto.assignerName,
    executorName: dto.executorName,
    dueTime: dto.dueTime,
    status: dto.status as TaskStatus,
    taskContent: dto.taskContent,
    nextAction: dto.nextAction,
    priority: normalizeTaskPriority(dto.priority)
  };
}

export function adaptApprovalRequestDto(dto: ApprovalRequestDto): ApprovalRequest {
  return {
    id: dto.id,
    customerId: dto.customerId,
    approvalType: dto.approvalType,
    applicantName: dto.applicantName,
    approverName: dto.approverName,
    status: dto.status as ApprovalStatus,
    reason: dto.reason,
    applyReason: dto.reason,
    applyTime: dto.applyTime,
    remark: dto.remark
  };
}

function normalizeTaskPriority(priority?: string): TaskPriority | undefined {
  if (!priority) return undefined;
  if (priority === '高') return '紧急';
  if (priority === '中') return '重要';
  if (priority === '低') return '普通';
  return priority as TaskPriority;
}
