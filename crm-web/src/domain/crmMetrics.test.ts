import { describe, expect, it } from 'vitest';
import {
  getApprovalSummary,
  getOpportunityStageSummary,
  getPublicPoolCustomers,
  getSalespersonHoldings
} from './crmMetrics';
import type { ApprovalRequest, Customer, Opportunity } from './types';

describe('crmMetrics', () => {
  const customers: Customer[] = [
    {
      id: 1,
      customerName: '龙岗水务集团',
      customerType: '集团',
      customerSource: 'Excel导入',
      ownerName: '侯志刚',
      status: '正常'
    },
    {
      id: 2,
      customerName: '横岗水司',
      customerType: '水司',
      customerSource: '离职继承',
      status: '待分配'
    },
    {
      id: 3,
      customerName: '荷坳水厂',
      customerType: '水厂',
      customerSource: '公海领取',
      ownerName: '肖又兵',
      status: '公海'
    }
  ];

  it('returns opportunity counts for all fixed stages in business order', () => {
    const opportunities: Opportunity[] = [
      {
        id: 1,
        customerId: 1,
        opportunityName: '中心城水厂加药系统改造项目',
        ownerName: '侯志刚',
        stage: '初步接洽 10%',
        winRate: 10,
        status: '进行中'
      },
      {
        id: 2,
        customerId: 1,
        opportunityName: '横岗水司设备更新',
        ownerName: '肖又兵',
        stage: '方案/报价',
        winRate: 60,
        status: '进行中'
      }
    ];

    expect(getOpportunityStageSummary(opportunities).map((item) => [item.stage, item.count])).toEqual([
      ['初步接洽 10%', 1],
      ['需求确定', 0],
      ['方案/报价', 1],
      ['谈判审核', 0],
      ['赢单', 0]
    ]);
  });

  it('treats public pool and unassigned customers as pool workbench items', () => {
    expect(getPublicPoolCustomers(customers).map((customer) => customer.customerName)).toEqual(['横岗水司', '荷坳水厂']);
  });

  it('counts salesperson current customer holdings and pending approvals', () => {
    const approvals: ApprovalRequest[] = [
      {
        id: 1,
        customerId: 2,
        approvalType: '领取公海客户',
        applicantName: '肖又兵',
        status: '待审批'
      },
      {
        id: 2,
        customerId: 1,
        approvalType: '客户转移',
        applicantName: '侯志刚',
        status: '已通过'
      }
    ];

    expect(
      getSalespersonHoldings(customers, {
        contactCustomerIds: new Set([3]),
        activityCustomerIds: new Set(),
        opportunityCustomerIds: new Set(),
        taskCustomerIds: new Set(),
        approvalCustomerIds: new Set(),
        publicPoolCustomerIds: new Set([2, 3])
      })
    ).toEqual([{ ownerName: '肖又兵', customerCount: 1 }]);
    expect(getApprovalSummary(approvals)).toEqual({ pending: 1, approved: 1, rejected: 0 });
  });
});
