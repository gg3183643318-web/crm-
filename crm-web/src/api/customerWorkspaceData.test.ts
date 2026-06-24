import { describe, expect, it, vi } from 'vitest';
import { loadCustomerWorkspaceData } from './customerWorkspaceData';
import type { CustomerWorkspaceApiClient } from './customerWorkspaceData';

describe('loadCustomerWorkspaceData', () => {
  it('loads customer workspace DTOs and adapts them to frontend structures', async () => {
    const api: CustomerWorkspaceApiClient = {
      getCustomerTree: vi.fn().mockResolvedValue([
        {
          id: 1,
          customerName: '龙岗水务集团',
          customerType: '集团',
          customerSource: 'Excel导入',
          companyWechat: 'lg-water-office',
          status: '正常',
          children: [
            {
              id: 3,
              customerName: '中心城水厂',
              customerType: '水厂',
              parentCustomerId: 1,
              customerSource: 'Excel导入',
              companyWechat: 'center-water-office',
              status: '正常'
            }
          ]
        }
      ]),
      getCustomer: vi.fn().mockResolvedValue({
        id: 3,
        customerName: '中心城水厂',
        customerShortName: '中心城',
        customerType: '水厂',
        parentCustomerId: 1,
        customerSource: 'Excel导入',
        companyWechat: 'center-water-office',
        enterpriseWechat: '中心城水厂企微',
        customerGroupWechat: '中心城项目群',
        officialAccount: '中心城水厂公众号',
        ownerName: '侯志刚',
        status: '正常'
      }),
      getCustomerContacts: vi.fn().mockResolvedValue([
        {
          id: 101,
          customerId: 3,
          name: '徐耀琳',
          mobile: '13713917218',
          wechat: 'xyl-water',
          influenceLevel: '影响人',
          isPrimary: false,
          status: '正常'
        }
      ]),
      getCustomerActivities: vi.fn().mockResolvedValue([
        {
          id: 301,
          customerId: 3,
          opportunityId: 201,
          contactIds: [101],
          title: '拜访中心城水厂',
          activityType: '拜访',
          activityTime: '2026-06-07 21:49',
          content: '了解加药系统改造计划',
          nextFollowTime: '2026-06-30 09:00',
          creatorName: '侯志刚'
        }
      ]),
      getCustomerOpportunities: vi.fn().mockResolvedValue([
        {
          id: 201,
          customerId: 3,
          opportunityName: '中心城水厂加药系统改造项目',
          ownerName: '侯志刚',
          stage: '初步接洽 10%',
          winRate: 10,
          status: '进行中',
          nextAction: '补充现场设备参数和预算范围'
        }
      ]),
      getCustomerTasks: vi.fn().mockResolvedValue([
        {
          id: 401,
          customerId: 3,
          opportunityId: 201,
          taskTitle: '本周补充中心城水厂改造需求',
          taskType: '补充资料',
          assignerName: '老板',
          executorName: '侯志刚',
          dueTime: '2026-06-26 18:00',
          status: '进行中',
          priority: '高',
          taskContent: '确认预算范围、现场设备参数和决策链。',
          nextAction: '补充预算范围和现场设备参数'
        }
      ]),
      getCustomerApprovals: vi.fn().mockResolvedValue([
        {
          id: 504,
          customerId: 3,
          applicantName: '侯志刚',
          approvalType: '客户折扣申请',
          reason: '中心城水厂加药系统改造项目需要提前申请报价折扣。',
          status: '待审批',
          applyTime: '2026-06-22 10:15',
          approverName: '销售主管',
          remark: '用于客户工作台审批演示数据。'
        }
      ])
    };

    const data = await loadCustomerWorkspaceData(3, { api });

    expect(api.getCustomerTree).toHaveBeenCalledOnce();
    expect(api.getCustomer).toHaveBeenCalledWith(3);
    expect(api.getCustomerContacts).toHaveBeenCalledWith(3);
    expect(api.getCustomerActivities).toHaveBeenCalledWith(3);
    expect(api.getCustomerOpportunities).toHaveBeenCalledWith(3);
    expect(api.getCustomerTasks).toHaveBeenCalledWith(3);
    expect(api.getCustomerApprovals).toHaveBeenCalledWith(3);

    expect(data.customerTree[0]).toMatchObject({
      id: 1,
      companyWechat: 'lg-water-office',
      children: [{ id: 3, companyWechat: 'center-water-office', children: [] }]
    });
    expect(data.customer).toMatchObject({
      id: 3,
      companyWechat: 'center-water-office',
      enterpriseWechat: '中心城水厂企微',
      customerGroupWechat: '中心城项目群',
      officialAccount: '中心城水厂公众号'
    });
    expect(data.contacts[0]).toMatchObject({
      wechat: 'xyl-water',
      influenceLevel: '影响人'
    });
    expect(data.activities[0]).toMatchObject({
      nextFollowTime: '2026-06-30 09:00'
    });
    expect(data.opportunities[0]).toMatchObject({
      nextAction: '补充现场设备参数和预算范围'
    });
    expect(data.tasks[0]).toMatchObject({
      priority: '紧急',
      nextAction: '补充预算范围和现场设备参数'
    });
    expect(data.approvals[0]).toMatchObject({
      reason: '中心城水厂加药系统改造项目需要提前申请报价折扣。',
      applyReason: '中心城水厂加药系统改造项目需要提前申请报价折扣。',
      remark: '用于客户工作台审批演示数据。'
    });
  });
});
