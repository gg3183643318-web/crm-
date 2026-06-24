import { afterEach, describe, expect, it, vi } from 'vitest';
import { createCustomersApi } from './customersApi';

describe('customersApi', () => {
  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it('calls customer P0 endpoints with documented paths', async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: () => Promise.resolve({ code: 0, message: 'success', data: [] })
    });
    vi.stubGlobal('fetch', fetchMock);

    const customersApi = createCustomersApi({ baseUrl: '/api' });

    await customersApi.getCustomerTree({ keyword: '龙岗', customerType: '集团' });
    await customersApi.getCustomer(3);
    await customersApi.getCustomerContacts(3);
    await customersApi.getCustomerActivities(3, { activityType: '拜访' });
    await customersApi.getCustomerOpportunities(3, { stage: '初步接洽 10%' });
    await customersApi.getCustomerTasks(3, { status: '进行中' });
    await customersApi.getCustomerApprovals(3, { status: '待审批' });

    expect(fetchMock.mock.calls.map(([url]) => url)).toEqual([
      '/api/customers/tree?keyword=%E9%BE%99%E5%B2%97&customerType=%E9%9B%86%E5%9B%A2',
      '/api/customers/3',
      '/api/customers/3/contacts',
      '/api/customers/3/activities?activityType=%E6%8B%9C%E8%AE%BF',
      '/api/customers/3/opportunities?stage=%E5%88%9D%E6%AD%A5%E6%8E%A5%E6%B4%BD+10%25',
      '/api/customers/3/tasks?status=%E8%BF%9B%E8%A1%8C%E4%B8%AD',
      '/api/customers/3/approvals?status=%E5%BE%85%E5%AE%A1%E6%89%B9'
    ]);
  });

  it('unwraps customer sub-resource ApiResponse payloads', async () => {
    const fetchMock = vi
      .fn()
      .mockResolvedValueOnce({
        ok: true,
        json: () =>
          Promise.resolve({
            code: 0,
            message: 'success',
            data: [
              {
                id: 101,
                customerId: 3,
                name: '徐耀琳',
                wechat: 'xyl-water',
                influenceLevel: '影响人',
                isPrimary: false,
                status: '正常'
              }
            ]
          })
      })
      .mockResolvedValueOnce({
        ok: true,
        json: () =>
          Promise.resolve({
            code: 0,
            message: 'success',
            data: [
              {
                id: 301,
                customerId: 3,
                contactIds: [101],
                title: '拜访中心城水厂',
                activityType: '拜访',
                activityTime: '2026-06-07 21:49',
                content: '了解加药系统改造计划',
                nextFollowTime: '2026-06-30 09:00',
                creatorName: '侯志刚'
              }
            ]
          })
      })
      .mockResolvedValueOnce({
        ok: true,
        json: () =>
          Promise.resolve({
            code: 0,
            message: 'success',
            data: [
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
            ]
          })
      })
      .mockResolvedValueOnce({
        ok: true,
        json: () =>
          Promise.resolve({
            code: 0,
            message: 'success',
            data: [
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
                priority: '紧急',
                taskContent: '确认预算范围、现场设备参数和决策链。',
                nextAction: '补充预算范围和现场设备参数'
              }
            ]
          })
      })
      .mockResolvedValueOnce({
        ok: true,
        json: () =>
          Promise.resolve({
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
          })
      });
    vi.stubGlobal('fetch', fetchMock);

    const customersApi = createCustomersApi({ baseUrl: '/api' });

    await expect(customersApi.getCustomerContacts(3)).resolves.toMatchObject([
      { id: 101, wechat: 'xyl-water', influenceLevel: '影响人' }
    ]);
    await expect(customersApi.getCustomerActivities(3)).resolves.toMatchObject([
      { id: 301, nextFollowTime: '2026-06-30 09:00' }
    ]);
    await expect(customersApi.getCustomerOpportunities(3)).resolves.toMatchObject([
      { id: 201, nextAction: '补充现场设备参数和预算范围' }
    ]);
    await expect(customersApi.getCustomerTasks(3)).resolves.toMatchObject([
      { id: 401, priority: '紧急', nextAction: '补充预算范围和现场设备参数' }
    ]);
    await expect(customersApi.getCustomerApprovals(3)).resolves.toMatchObject([
      { id: 504, approvalType: '客户折扣申请', reason: '中心城水厂加药系统改造项目需要提前申请报价折扣。' }
    ]);

    expect(fetchMock.mock.calls.map(([url]) => url)).toEqual([
      '/api/customers/3/contacts',
      '/api/customers/3/activities',
      '/api/customers/3/opportunities',
      '/api/customers/3/tasks',
      '/api/customers/3/approvals'
    ]);
  });

  it('posts customer duplicate-check requests and unwraps ApiResponse data', async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: () =>
        Promise.resolve({
          code: 0,
          message: 'success',
          data: {
            hasStrongDuplicate: true,
            hasWeakDuplicate: false,
            matches: [
              {
                customerId: 3,
                customerName: '中心城水厂',
                parentCustomerName: '龙城水务',
                ownerName: '侯志刚',
                status: '正常',
                duplicateLevel: 'STRONG',
                matchReasons: ['客户名称与上级客户重复'],
                recommendedAction: 'BLOCK_OR_MANAGER_OVERRIDE',
                confidence: 100
              }
            ]
          }
        })
    });
    vi.stubGlobal('fetch', fetchMock);

    const customersApi = createCustomersApi({ baseUrl: '/api' });

    await expect(
      customersApi.checkCustomerDuplicate({
        customerName: '中心城水厂',
        parentCustomerName: '龙城水务',
        mobile: '13713917218',
        contactMobile: '13713917218',
        unifiedSocialCreditCode: '91440300QA',
        customerShortName: '中心'
      })
    ).resolves.toMatchObject({
      hasStrongDuplicate: true,
      matches: [
        {
          customerId: 3,
          customerName: '中心城水厂',
          duplicateLevel: 'STRONG',
          recommendedAction: 'BLOCK_OR_MANAGER_OVERRIDE'
        }
      ]
    });

    expect(fetchMock).toHaveBeenCalledWith('/api/customers/duplicate-check', {
      body: JSON.stringify({
        customerName: '中心城水厂',
        parentCustomerName: '龙城水务',
        mobile: '13713917218',
        contactMobile: '13713917218',
        unifiedSocialCreditCode: '91440300QA',
        customerShortName: '中心'
      }),
      headers: { Accept: 'application/json', 'Content-Type': 'application/json' },
      method: 'POST'
    });
  });

  it('surfaces duplicate-check ApiResponse errors as rejected requests', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        ok: true,
        json: () => Promise.resolve({ code: 40001, message: '编辑查重客户不存在: 999', data: null })
      })
    );

    const customersApi = createCustomersApi({ baseUrl: '/api' });

    await expect(customersApi.checkCustomerDuplicate({ customerId: 999, customerName: '中心城水厂' })).rejects.toMatchObject({
      code: 40001,
      message: '编辑查重客户不存在: 999'
    });
  });

  it('posts customer activity creation requests and unwraps ApiResponse data', async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: () =>
        Promise.resolve({
          code: 0,
          message: 'success',
          data: {
            id: 900301,
            customerId: 3,
            contactIds: [101],
            opportunityId: 201,
            title: '拜访中心城水厂确认改造计划',
            activityType: '拜访',
            activityTime: '2026-06-23 09:30',
            content: '与徐耀琳沟通设备运行情况。',
            nextFollowTime: '2026-06-30 10:00',
            creatorName: '系统默认用户'
          }
        })
    });
    vi.stubGlobal('fetch', fetchMock);

    const customersApi = createCustomersApi({ baseUrl: '/api' });

    await expect(
      customersApi.createCustomerActivity(3, {
        contactIds: [101],
        activityType: '拜访',
        activityTime: '2026-06-23 09:30',
        title: '拜访中心城水厂确认改造计划',
        content: '与徐耀琳沟通设备运行情况。',
        nextFollowTime: '2026-06-30 10:00',
        opportunityId: 201
      })
    ).resolves.toMatchObject({
      id: 900301,
      customerId: 3,
      contactIds: [101],
      activityType: '拜访',
      title: '拜访中心城水厂确认改造计划',
      creatorName: '系统默认用户'
    });

    expect(fetchMock).toHaveBeenCalledWith('/api/customers/3/activities', {
      body: JSON.stringify({
        contactIds: [101],
        activityType: '拜访',
        activityTime: '2026-06-23 09:30',
        title: '拜访中心城水厂确认改造计划',
        content: '与徐耀琳沟通设备运行情况。',
        nextFollowTime: '2026-06-30 10:00',
        opportunityId: 201
      }),
      headers: { Accept: 'application/json', 'Content-Type': 'application/json' },
      method: 'POST'
    });
  });

  it('surfaces customer activity creation ApiResponse errors as rejected requests', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        ok: true,
        json: () => Promise.resolve({ code: 400, message: '联系人不属于当前客户', data: null })
      })
    );

    const customersApi = createCustomersApi({ baseUrl: '/api' });

    await expect(
      customersApi.createCustomerActivity(3, {
        contactIds: [999],
        activityType: '拜访',
        activityTime: '2026-06-23 09:30',
        title: '错误联系人活动',
        content: '联系人不属于当前客户。'
      })
    ).rejects.toMatchObject({
      code: 400,
      message: '联系人不属于当前客户'
    });
  });
});
