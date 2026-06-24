import { describe, expect, it } from 'vitest';
import {
  adaptActivityRecordDto,
  adaptApprovalRequestDto,
  adaptContactDto,
  adaptCustomerDto,
  adaptCustomerTreeDto,
  adaptOpportunityDto,
  adaptTaskDto,
  unwrapApiResponseData
} from './customerAdapters';
import type {
  ActivityRecordDto,
  ApprovalRequestDto,
  ContactDto,
  CustomerTreeNodeDto,
  OpportunityDto
} from './customerAdapters';
import type { ApiEnvelope } from './httpClient';

describe('customerAdapters', () => {
  it('maps backend CustomerTreeNodeDto to frontend CustomerTreeNode recursively', () => {
    const backendDto = [
      {
        id: 1,
        customerName: '龙岗水务集团',
        customerShortName: '龙岗水务',
        customerType: '集团',
        customerSource: 'Excel导入',
        companyWechat: 'lg-water-office',
        enterpriseWechat: '龙岗水务企微',
        customerGroupWechat: '龙岗水务客户群',
        officialAccount: '龙岗水务公众号',
        ownerName: '侯志刚',
        status: '正常',
        lastFollowTime: '2026-06-07 21:49',
        children: [
          {
            id: 2,
            customerName: '龙城水务',
            customerType: '水司',
            parentCustomerId: 1,
            customerSource: 'Excel导入',
            ownerName: '侯志刚',
            status: '正常',
            children: [
              {
                id: 3,
                customerName: '中心城水厂',
                customerType: '水厂',
                parentCustomerId: 2,
                customerSource: 'Excel导入',
                status: '正常'
              }
            ]
          }
        ]
      }
    ];

    const tree = adaptCustomerTreeDto(backendDto);

    expect(tree[0].customerName).toBe('龙岗水务集团');
    expect(tree[0].children[0].customerName).toBe('龙城水务');
    expect(tree[0].children[0].children[0]).toMatchObject({
      id: 3,
      customerName: '中心城水厂',
      customerType: '水厂',
      customerSource: 'Excel导入',
      status: '正常',
      children: []
    });
  });

  it('maps backend CustomerDto to frontend Customer detail shape', () => {
    const customer = adaptCustomerDto({
      id: 3,
      customerName: '中心城水厂',
      customerShortName: '中心城',
      customerType: '水厂',
      parentCustomerId: 2,
      unifiedSocialCreditCode: '91440300MA0000000X',
      phone: '13972716789',
      industry: '水务/环保',
      province: '广东省',
      city: '深圳市',
      district: '龙岗区',
      address: '深圳市龙岗区中心城水厂',
      customerLevel: 'B(普通客户)',
      customerSource: 'Excel导入',
      companyWechat: 'center-water-office',
      enterpriseWechat: '中心城水厂企微',
      customerGroupWechat: '中心城项目群',
      officialAccount: '中心城水厂公众号',
      ownerName: '侯志刚',
      status: '正常',
      lastFollowTime: '2026-06-12 10:30',
      nextFollowTime: '2026-06-30 09:00',
      createdTime: '2026-05-06 09:24',
      remark: '从集团关系表导入'
    });

    expect(customer).toEqual({
      id: 3,
      customerName: '中心城水厂',
      customerShortName: '中心城',
      customerType: '水厂',
      parentCustomerId: 2,
      unifiedSocialCreditCode: '91440300MA0000000X',
      phone: '13972716789',
      industry: '水务/环保',
      province: '广东省',
      city: '深圳市',
      district: '龙岗区',
      address: '深圳市龙岗区中心城水厂',
      customerLevel: 'B(普通客户)',
      customerSource: 'Excel导入',
      companyWechat: 'center-water-office',
      enterpriseWechat: '中心城水厂企微',
      customerGroupWechat: '中心城项目群',
      officialAccount: '中心城水厂公众号',
      ownerName: '侯志刚',
      status: '正常',
      lastFollowTime: '2026-06-12 10:30',
      nextFollowTime: '2026-06-30 09:00',
      createdTime: '2026-05-06 09:24',
      remark: '从集团关系表导入'
    });
  });

  it('uses generic backend wechat as a fallback customer group display value', () => {
    const customer = adaptCustomerDto({
      id: 3,
      customerName: '中心城水厂',
      customerType: '水厂',
      customerSource: 'Excel导入',
      wechat: '中心城项目群',
      status: '正常'
    });

    expect(customer).toMatchObject({
      companyWechat: undefined,
      enterpriseWechat: undefined,
      customerGroupWechat: '中心城项目群',
      officialAccount: undefined
    });
  });

  it('keeps split customer WeChat fields ahead of generic backend wechat', () => {
    const customer = adaptCustomerDto({
      id: 3,
      customerName: '中心城水厂',
      customerType: '水厂',
      customerSource: 'Excel导入',
      wechat: '旧接口通用微信',
      companyWechat: 'center-water-office',
      enterpriseWechat: '中心城水厂企微',
      customerGroupWechat: '中心城项目群',
      officialAccount: '中心城水厂公众号',
      status: '正常'
    });

    expect(customer).toMatchObject({
      companyWechat: 'center-water-office',
      enterpriseWechat: '中心城水厂企微',
      customerGroupWechat: '中心城项目群',
      officialAccount: '中心城水厂公众号'
    });
  });

  it('maps customer wechatInfo object into split frontend fields', () => {
    const customer = adaptCustomerDto({
      id: 3,
      customerName: '中心城水厂',
      customerType: '水厂',
      customerSource: 'Excel导入',
      wechatInfo: {
        companyWechat: 'center-water-office',
        enterpriseWechat: '中心城水厂企微',
        customerGroupWechat: '中心城项目群',
        officialAccount: '中心城水厂公众号'
      },
      status: '正常'
    });

    expect(customer).toMatchObject({
      companyWechat: 'center-water-office',
      enterpriseWechat: '中心城水厂企微',
      customerGroupWechat: '中心城项目群',
      officialAccount: '中心城水厂公众号'
    });
  });

  it('safely maps customer wechatInfo JSON strings and ignores invalid JSON', () => {
    const customer = adaptCustomerDto({
      id: 3,
      customerName: '中心城水厂',
      customerType: '水厂',
      customerSource: 'Excel导入',
      wechatInfo: JSON.stringify({
        companyWechat: 'center-water-office',
        enterpriseWechat: '中心城水厂企微',
        customerGroupWechat: '中心城项目群',
        officialAccount: '中心城水厂公众号'
      }),
      status: '正常'
    });

    const invalidWechatInfoCustomer = adaptCustomerDto({
      id: 7,
      customerName: '武汉某水务公司',
      customerType: '公司',
      customerSource: '销售自拓',
      wechat: '武汉水务关系维护群',
      wechatInfo: '{invalid-json',
      status: '正常'
    });

    expect(customer).toMatchObject({
      companyWechat: 'center-water-office',
      enterpriseWechat: '中心城水厂企微',
      customerGroupWechat: '中心城项目群',
      officialAccount: '中心城水厂公众号'
    });
    expect(invalidWechatInfoCustomer.customerGroupWechat).toBe('武汉水务关系维护群');
  });

  it('keeps split fields ahead of wechatInfo and generic wechat in mixed customer input', () => {
    const customer = adaptCustomerDto({
      id: 3,
      customerName: '中心城水厂',
      customerType: '水厂',
      customerSource: 'Excel导入',
      wechat: '旧接口通用微信',
      companyWechat: '直接公司微信',
      wechatInfo: {
        companyWechat: 'wechatInfo 公司微信',
        enterpriseWechat: 'wechatInfo 企业微信',
        customerGroupWechat: 'wechatInfo 客户群',
        officialAccount: 'wechatInfo 公众号'
      },
      status: '正常'
    });

    expect(customer).toMatchObject({
      companyWechat: '直接公司微信',
      enterpriseWechat: 'wechatInfo 企业微信',
      customerGroupWechat: 'wechatInfo 客户群',
      officialAccount: 'wechatInfo 公众号'
    });
  });

  it('unwraps ApiResponse data before adapting to frontend structures', () => {
    const response: ApiEnvelope<CustomerTreeNodeDto[]> = {
      code: 0,
      message: 'success',
      data: [
        {
          id: 7,
          customerName: '武汉某水务公司',
          customerType: '公司',
          customerSource: '销售自拓',
          companyWechat: 'wuhan-water-office',
          status: '正常',
          children: []
        }
      ]
    };

    const tree = adaptCustomerTreeDto(unwrapApiResponseData(response));

    expect(tree).toHaveLength(1);
    expect(tree[0]).toMatchObject({
      id: 7,
      customerName: '武汉某水务公司',
      customerType: '公司',
      customerSource: '销售自拓',
      companyWechat: 'wuhan-water-office',
      status: '正常',
      children: []
    });
  });

  it('normalizes legacy backend task priority and keeps next action', () => {
    expect(
      adaptTaskDto({
        id: 401,
        customerId: 3,
        taskTitle: '本周补充中心城水厂改造需求',
        taskType: '补充资料',
        assignerName: '老板',
        executorName: '侯志刚',
        dueTime: '2026-06-26 18:00',
        status: '进行中',
        priority: '高',
        taskContent: '确认预算范围、现场设备参数和决策链。',
        nextAction: '补充预算范围和现场设备参数'
      })
    ).toMatchObject({
      priority: '紧急',
      nextAction: '补充预算范围和现场设备参数'
    });

    expect(adaptTaskDto({ id: 402, customerId: 7, taskTitle: '跟进客户', taskType: '电话跟进', assignerName: '主管', executorName: '肖又兵', status: '待处理', priority: '中' }).priority).toBe('重要');
    expect(adaptTaskDto({ id: 403, customerId: 8, taskTitle: '普通任务', taskType: '资料整理', assignerName: '主管', executorName: '李敏', status: '待处理', priority: '低' }).priority).toBe('普通');
    expect(adaptTaskDto({ id: 404, customerId: 8, taskTitle: '新字典任务', taskType: '资料整理', assignerName: '主管', executorName: '李敏', status: '待处理', priority: '普通' }).priority).toBe('普通');
  });

  it('maps approval request DTOs and keeps workflow fields', () => {
    const response: ApiEnvelope<ApprovalRequestDto[]> = {
      code: 0,
      message: 'success',
      data: [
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
      ]
    };

    expect(unwrapApiResponseData(response).map(adaptApprovalRequestDto)).toEqual([
      {
        id: 504,
        customerId: 3,
        applicantName: '侯志刚',
        approvalType: '客户折扣申请',
        reason: '中心城水厂加药系统改造项目需要提前申请报价折扣。',
        applyReason: '中心城水厂加药系统改造项目需要提前申请报价折扣。',
        status: '待审批',
        applyTime: '2026-06-22 10:15',
        approverName: '销售主管',
        remark: '用于客户工作台审批演示数据。'
      }
    ]);
  });

  it('maps contact DTOs and keeps WeChat and influence level fields', () => {
    const response: ApiEnvelope<ContactDto[]> = {
      code: 0,
      message: 'success',
      data: [
        {
          id: 101,
          customerId: 3,
          name: '徐耀琳',
          mobile: '13713917218',
          phone: '0755-12345678',
          wechat: 'xyl-water',
          departmentName: '管网部',
          position: '部长',
          contactRole: '管网部部长',
          influenceLevel: '影响人',
          isPrimary: false,
          status: '正常'
        }
      ]
    };

    expect(unwrapApiResponseData(response).map(adaptContactDto)).toEqual([
      {
        id: 101,
        customerId: 3,
        name: '徐耀琳',
        mobile: '13713917218',
        phone: '0755-12345678',
        wechat: 'xyl-water',
        departmentName: '管网部',
        position: '部长',
        contactRole: '管网部部长',
        influenceLevel: '影响人',
        isPrimary: false,
        status: '正常'
      }
    ]);
  });

  it('maps activity record DTOs and keeps next follow time without next action', () => {
    const activity = adaptActivityRecordDto({
      id: 301,
      customerId: 3,
      opportunityId: 201,
      contactIds: [101, 103],
      title: '拜访中心城水厂，了解加药系统改造计划',
      activityType: '拜访',
      activityPurpose: '搜索项目',
      activityTime: '2026-06-07 21:49',
      content: '客户年内可能有加药系统改造需求。',
      customerFeedback: '客户希望先看初步方案和同类案例。',
      followResult: '需再次跟进',
      nextFollowTime: '2026-06-30 09:00',
      creatorName: '侯志刚'
    } satisfies ActivityRecordDto);

    expect(activity).toEqual({
      id: 301,
      customerId: 3,
      opportunityId: 201,
      contactIds: [101, 103],
      title: '拜访中心城水厂，了解加药系统改造计划',
      activityType: '拜访',
      activityPurpose: '搜索项目',
      activityTime: '2026-06-07 21:49',
      content: '客户年内可能有加药系统改造需求。',
      customerFeedback: '客户希望先看初步方案和同类案例。',
      followResult: '需再次跟进',
      nextFollowTime: '2026-06-30 09:00',
      creatorName: '侯志刚'
    });
    expect('nextAction' in activity).toBe(false);
  });

  it('maps opportunity DTOs and keeps next action', () => {
    const opportunity = adaptOpportunityDto({
      id: 201,
      customerId: 3,
      opportunityName: '中心城水厂加药系统改造项目',
      ownerName: '侯志刚',
      amount: 350000,
      expectedCloseDate: '2026-12-31',
      stage: '初步接洽 10%',
      winRate: 10,
      status: '进行中',
      opportunitySource: '客户维护产生',
      nextAction: '补充现场设备参数和预算范围',
      latestActivityTime: '2026-06-12 10:30'
    } satisfies OpportunityDto);

    expect(opportunity).toEqual({
      id: 201,
      customerId: 3,
      opportunityName: '中心城水厂加药系统改造项目',
      ownerName: '侯志刚',
      amount: 350000,
      expectedCloseDate: '2026-12-31',
      stage: '初步接洽 10%',
      winRate: 10,
      status: '进行中',
      opportunitySource: '客户维护产生',
      nextAction: '补充现场设备参数和预算范围',
      latestActivityTime: '2026-06-12 10:30'
    });
  });
});
