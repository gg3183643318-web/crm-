export type CustomerType = '集团' | '水司' | '水厂' | '公司' | '政府单位' | '其他';
export type CustomerStatus = '正常' | '待分配' | '待接收' | '公海' | '流失' | '废弃';
export type CustomerSource = 'Excel导入' | '销售自拓' | '外部咨询' | '公司分配' | '公海领取' | '离职继承' | '其他';
export type OpportunityStage = '初步接洽 10%' | '需求确定' | '方案/报价' | '谈判审核' | '赢单';
export type OpportunityStatus = '进行中' | '赢单' | '输单' | '暂停';
export type ActivityType = '拜访' | '电话' | '微信' | '会议' | '来电' | '其他';
export type TaskStatus = '待处理' | '进行中' | '已完成' | '已取消' | '逾期';
export type TaskPriority = '紧急' | '重要' | '普通';
export type ApprovalStatus = '待审批' | '已通过' | '已驳回' | '已撤回';

export interface Customer {
  id: number;
  customerName: string;
  customerShortName?: string;
  customerType: CustomerType;
  parentCustomerId?: number;
  unifiedSocialCreditCode?: string;
  phone?: string;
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
  customerSource: CustomerSource;
  ownerName?: string;
  status: CustomerStatus;
  lastFollowTime?: string;
  nextFollowTime?: string;
  createdTime?: string;
  remark?: string;
}

export interface Contact {
  id: number;
  customerId: number;
  name: string;
  mobile?: string;
  phone?: string;
  wechat?: string;
  departmentName?: string;
  position?: string;
  contactRole?: string;
  influenceLevel?: '关键决策人' | '影响人' | '使用人' | '信息提供人' | '未知';
  isPrimary: boolean;
  status: '正常' | '离职' | '无效';
}

export interface ActivityRecord {
  id: number;
  customerId: number;
  opportunityId?: number;
  contactIds: number[];
  title: string;
  activityType: ActivityType;
  activityPurpose?: string;
  activityTime: string;
  content: string;
  customerFeedback?: string;
  followResult?: string;
  nextFollowTime?: string;
  creatorName: string;
}

export interface Opportunity {
  id: number;
  customerId: number;
  opportunityName: string;
  ownerName: string;
  amount?: number;
  expectedCloseDate?: string;
  stage: OpportunityStage;
  winRate: number;
  status: OpportunityStatus;
  opportunitySource?: string;
  nextAction?: string;
  latestActivityTime?: string;
}

export interface TaskItem {
  id: number;
  customerId: number;
  opportunityId?: number;
  taskTitle: string;
  taskType: string;
  assignerName: string;
  executorName: string;
  dueTime?: string;
  status: TaskStatus;
  taskContent?: string;
  nextAction?: string;
  priority?: TaskPriority;
}

export interface ApprovalRequest {
  id: number;
  customerId: number;
  approvalType: string;
  applicantName: string;
  approverName?: string;
  status: ApprovalStatus;
  reason?: string;
  applyReason?: string;
  applyTime?: string;
  remark?: string;
}

export interface CustomerTreeNode extends Customer {
  children: CustomerTreeNode[];
}
