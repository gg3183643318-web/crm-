import { describe, expect, it, vi } from 'vitest';
import { loadCustomerWorkspaceDataBySource } from './customerWorkspaceDataSource';
import type { CustomerWorkspaceData } from './customerWorkspaceData';

function createApiData(): CustomerWorkspaceData {
  return {
    customerTree: [
      {
        id: 99,
        customerName: 'API 客户',
        customerType: '公司',
        customerSource: '公司分配',
        status: '正常',
        children: []
      }
    ],
    customer: {
      id: 99,
      customerName: 'API 客户',
      customerType: '公司',
      customerSource: '公司分配',
      status: '正常',
      companyWechat: 'api-company-wechat'
    },
    contacts: [],
    activities: [],
    opportunities: [],
    tasks: [],
    approvals: []
  };
}

describe('loadCustomerWorkspaceDataBySource', () => {
  it('uses mock data by default and keeps the demo stable', async () => {
    const apiLoader = vi.fn().mockResolvedValue(createApiData());

    const data = await loadCustomerWorkspaceDataBySource(3, { apiLoader });

    expect(apiLoader).not.toHaveBeenCalled();
    expect(data.customer).toMatchObject({
      id: 3,
      customerName: '中心城水厂',
      companyWechat: 'center-water-office'
    });
    expect(data.customerTree[0]).toMatchObject({
      id: 1,
      customerName: '龙岗水务集团'
    });
    expect(data.contacts.map((contact) => contact.id)).toEqual([101, 102, 103]);
    expect(data.opportunities[0]).toMatchObject({
      id: 201,
      nextAction: '补充现场设备参数和预算范围'
    });
    expect(data.tasks[0]).toMatchObject({
      id: 401,
      priority: '紧急',
      nextAction: '补充预算范围和现场设备参数'
    });
  });

  it('uses the API aggregation loader in explicit api mode', async () => {
    const apiData = createApiData();
    const apiLoader = vi.fn().mockResolvedValue(apiData);

    await expect(loadCustomerWorkspaceDataBySource(99, { source: 'api', apiLoader })).resolves.toBe(apiData);

    expect(apiLoader).toHaveBeenCalledWith(99);
  });

  it('throws a clear error when api mode fails', async () => {
    const apiLoader = vi.fn().mockRejectedValue(new Error('API customer workspace load failed'));

    await expect(loadCustomerWorkspaceDataBySource(3, { source: 'api', apiLoader })).rejects.toThrow(
      'API customer workspace load failed'
    );
  });
});
