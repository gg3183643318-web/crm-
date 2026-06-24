import { describe, expect, it } from 'vitest';
import { buildCustomerTree, flattenCustomerTree, getCustomerNodeKind, getRealCustomers } from './customerGraph';
import type { Customer } from './types';

describe('customerGraph', () => {
  it('builds group-water-company-water-plant hierarchy from parent ids', () => {
    const customers: Customer[] = [
      {
        id: 1,
        customerName: '龙岗水务集团',
        customerType: '集团',
        customerSource: 'Excel导入',
        status: '正常'
      },
      {
        id: 2,
        customerName: '龙城水务',
        customerType: '水司',
        parentCustomerId: 1,
        customerSource: 'Excel导入',
        status: '正常'
      },
      {
        id: 3,
        customerName: '中心城水厂',
        customerType: '水厂',
        parentCustomerId: 2,
        customerSource: 'Excel导入',
        status: '正常'
      }
    ];

    const tree = buildCustomerTree(customers);

    expect(tree).toHaveLength(1);
    expect(tree[0].customerName).toBe('龙岗水务集团');
    expect(tree[0].children[0].customerName).toBe('龙城水务');
    expect(tree[0].children[0].children[0].customerName).toBe('中心城水厂');
    expect(flattenCustomerTree(tree).map((node) => node.customerName)).toEqual([
      '龙岗水务集团',
      '龙城水务',
      '中心城水厂'
    ]);
  });

  it('separates organization nodes from real sales customers', () => {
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
        customerName: '龙城水务',
        customerType: '水司',
        parentCustomerId: 1,
        customerSource: 'Excel导入',
        ownerName: '侯志刚',
        status: '正常'
      },
      {
        id: 3,
        customerName: '中心城水厂',
        customerType: '水厂',
        parentCustomerId: 2,
        customerSource: 'Excel导入',
        ownerName: '侯志刚',
        status: '正常'
      },
      {
        id: 4,
        customerName: '新建无互动水厂',
        customerType: '水厂',
        parentCustomerId: 2,
        customerSource: '销售自拓',
        ownerName: '李敏',
        status: '正常'
      },
      {
        id: 5,
        customerName: '横岗水司',
        customerType: '水司',
        parentCustomerId: 1,
        customerSource: 'Excel导入',
        status: '公海'
      }
    ];

    const realCustomers = getRealCustomers(customers, {
      contactCustomerIds: new Set([3]),
      activityCustomerIds: new Set(),
      opportunityCustomerIds: new Set(),
      taskCustomerIds: new Set(),
      approvalCustomerIds: new Set(),
      publicPoolCustomerIds: new Set([5])
    });

    expect(realCustomers.map((customer) => customer.customerName)).toEqual(['中心城水厂', '横岗水司']);
    expect(getCustomerNodeKind(customers[0], { contactCustomerIds: new Set(), activityCustomerIds: new Set(), opportunityCustomerIds: new Set(), taskCustomerIds: new Set(), approvalCustomerIds: new Set(), publicPoolCustomerIds: new Set() })).toBe('organization');
    expect(getCustomerNodeKind(customers[1], { contactCustomerIds: new Set(), activityCustomerIds: new Set(), opportunityCustomerIds: new Set(), taskCustomerIds: new Set(), approvalCustomerIds: new Set(), publicPoolCustomerIds: new Set() })).toBe('organization');
    expect(getCustomerNodeKind(customers[2], { contactCustomerIds: new Set([3]), activityCustomerIds: new Set(), opportunityCustomerIds: new Set(), taskCustomerIds: new Set(), approvalCustomerIds: new Set(), publicPoolCustomerIds: new Set() })).toBe('realCustomer');
    expect(getCustomerNodeKind(customers[3], { contactCustomerIds: new Set(), activityCustomerIds: new Set(), opportunityCustomerIds: new Set(), taskCustomerIds: new Set(), approvalCustomerIds: new Set(), publicPoolCustomerIds: new Set() })).toBe('organization');
  });

  it('requires direct business interaction evidence instead of type or owner alone', () => {
    const customers: Customer[] = [
      {
        id: 10,
        customerName: '纯类型水厂',
        customerType: '水厂',
        customerSource: '销售自拓',
        status: '正常'
      },
      {
        id: 11,
        customerName: '纯负责人公司',
        customerType: '公司',
        customerSource: '销售自拓',
        ownerName: '李敏',
        status: '正常'
      },
      {
        id: 12,
        customerName: '只有活动的水司',
        customerType: '水司',
        customerSource: '销售自拓',
        status: '正常'
      },
      {
        id: 13,
        customerName: '只有机会的集团',
        customerType: '集团',
        customerSource: '销售自拓',
        status: '正常'
      }
    ];

    const signals = {
      contactCustomerIds: new Set<number>(),
      activityCustomerIds: new Set([12]),
      opportunityCustomerIds: new Set([13]),
      taskCustomerIds: new Set<number>(),
      approvalCustomerIds: new Set<number>(),
      publicPoolCustomerIds: new Set<number>()
    };

    expect(getRealCustomers(customers, signals).map((customer) => customer.customerName)).toEqual([
      '只有活动的水司',
      '只有机会的集团'
    ]);
    expect(getCustomerNodeKind(customers[0], signals)).toBe('organization');
    expect(getCustomerNodeKind(customers[1], signals)).toBe('organization');
    expect(getCustomerNodeKind(customers[2], signals)).toBe('realCustomer');
    expect(getCustomerNodeKind(customers[3], signals)).toBe('realCustomer');
  });
});
