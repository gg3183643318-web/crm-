import { flushPromises, mount } from '@vue/test-utils';
import ElementPlus from 'element-plus';
import { describe, expect, it, vi } from 'vitest';
import CustomerWorkspace from './CustomerWorkspace.vue';
import type { CustomerWorkspaceData } from '../api/customerWorkspaceData';

function mountWorkspace(props: Record<string, unknown> = {}) {
  return mount(CustomerWorkspace, {
    props,
    global: {
      plugins: [ElementPlus]
    }
  });
}

function createApiWorkspaceData(): CustomerWorkspaceData {
  return {
    customerTree: [
      {
        id: 88,
        customerName: '接口水务公司',
        customerType: '公司',
        customerSource: '公司分配',
        status: '正常',
        children: []
      }
    ],
    customer: {
      id: 88,
      customerName: '接口水务公司',
      customerType: '公司',
      customerSource: '公司分配',
      status: '正常',
      ownerName: '接口销售',
      companyWechat: 'api-water-office',
      enterpriseWechat: '接口水务企微',
      customerGroupWechat: '接口项目群',
      officialAccount: '接口水务公众号'
    },
    contacts: [
      {
        id: 8801,
        customerId: 88,
        name: '接口联系人',
        wechat: 'api-contact-wechat',
        influenceLevel: '关键决策人',
        isPrimary: true,
        status: '正常'
      }
    ],
    activities: [
      {
        id: 88001,
        customerId: 88,
        contactIds: [8801],
        title: '接口联系人最近活动',
        activityType: '会议',
        activityTime: '2026-06-23 10:00',
        content: '确认接口联系人最近跟进展示。',
        creatorName: '接口销售'
      }
    ],
    opportunities: [
      {
        id: 201,
        customerId: 88,
        opportunityName: '中心城水厂加药系统改造项目',
        ownerName: '侯志刚',
        amount: 350000,
        expectedCloseDate: '2026-12-31',
        stage: '初步接洽 10%',
        winRate: 10,
        status: '进行中',
        nextAction: '补充现场设备参数和预算范围'
      }
    ],
    tasks: [
      {
        id: 401,
        customerId: 88,
        taskTitle: '本周补充中心城水厂改造需求',
        taskType: '补充资料',
        assignerName: '老板',
        executorName: '侯志刚',
        dueTime: '2026-06-26 18:00',
        status: '进行中',
        priority: '紧急',
        nextAction: '补充预算范围和现场设备参数'
      }
    ],
    approvals: [
      {
        id: 501,
        customerId: 88,
        approvalType: '领取公海客户',
        applicantName: '肖又兵',
        approverName: '销售主管',
        status: '待审批',
        applyReason: '近期与横岗水司有联系，申请领取继续跟进。',
        applyTime: '2026-06-21 09:12'
      }
    ]
  };
}

function createMixedNodeWorkspaceData(): CustomerWorkspaceData {
  return {
    customerTree: [
      {
        id: 880,
        customerName: '纯负责人公司',
        customerType: '公司',
        customerSource: '销售自拓',
        status: '正常',
        ownerName: '接口销售',
        children: [
          {
            id: 881,
            customerName: '只有活动水司',
            customerType: '水司',
            parentCustomerId: 880,
            customerSource: '销售自拓',
            status: '正常',
            children: []
          }
        ]
      }
    ],
    customer: {
      id: 880,
      customerName: '纯负责人公司',
      customerType: '公司',
      customerSource: '销售自拓',
      status: '正常',
      ownerName: '接口销售'
    },
    contacts: [],
    activities: [
      {
        id: 8801,
        customerId: 881,
        contactIds: [],
        title: '水司层级直接业务活动',
        activityType: '会议',
        activityTime: '2026-06-23 10:00',
        content: '只有活动也应计入真实客户。',
        creatorName: '接口销售'
      }
    ],
    opportunities: [],
    tasks: [],
    approvals: []
  };
}

describe('CustomerWorkspace', () => {
  it('keeps the default mock customer workspace behavior', async () => {
    const wrapper = mountWorkspace();

    await flushPromises();

    expect(wrapper.text()).toContain('中心城水厂');
    expect(wrapper.text()).toContain('客户类型');
    expect(wrapper.text()).toContain('联系人 (3)');
    expect(wrapper.text()).not.toContain('center-water-office');
    expect(wrapper.text()).not.toContain('xyl-water');
  });

  it('visually separates organization nodes from real customers in the tree by business evidence', async () => {
    const workspaceLoader = vi.fn().mockResolvedValue(createMixedNodeWorkspaceData());
    const wrapper = mountWorkspace({
      dataSource: 'api',
      workspaceLoader
    });

    await flushPromises();

    const treeText = wrapper.get('.tree-panel').text();
    expect(treeText).toContain('纯负责人公司');
    expect(treeText).toContain('只有活动水司');
    expect(treeText).toContain('组织节点');
    expect(treeText).toContain('真实客户');
  });

  it('keeps the contact tab scoped to the selected customer and points users to the global module', async () => {
    const wrapper = mountWorkspace();

    await flushPromises();

    expect(wrapper.text()).toContain('当前客户联系人');
    expect(wrapper.text()).toContain('全局联系人请从一级“联系人”模块查看');
  });

  it('shows latest follow-up activity in the selected customer contact tab', async () => {
    const workspaceLoader = vi.fn().mockResolvedValue(createApiWorkspaceData());
    const wrapper = mountWorkspace({
      dataSource: 'api',
      workspaceLoader
    });

    await flushPromises();

    expect(wrapper.text()).toContain('最近跟进/活动');
    expect(wrapper.text()).toContain('2026-06-23 10:00');
  });

  it('renders injected api-mode workspace data', async () => {
    const workspaceLoader = vi.fn().mockResolvedValue(createApiWorkspaceData());
    const wrapper = mountWorkspace({
      dataSource: 'api',
      workspaceLoader
    });

    await flushPromises();

    expect(workspaceLoader).toHaveBeenCalledWith(3, expect.objectContaining({ source: 'api' }));
    expect(wrapper.text()).toContain('接口水务公司');
    expect(wrapper.text()).toContain('api-water-office');
    expect(wrapper.text()).toContain('接口水务企微');
    expect(wrapper.text()).toContain('api-contact-wechat');
    expect(wrapper.text()).toContain('关键决策人');
  });

  it('renders real-api smoke fields for opportunities, tasks, and approvals', async () => {
    const workspaceLoader = vi.fn().mockResolvedValue(createApiWorkspaceData());
    const wrapper = mountWorkspace({
      dataSource: 'api',
      workspaceLoader
    });

    await flushPromises();

    expect(wrapper.text()).toContain('下一步动作');
    expect(wrapper.text()).toContain('补充现场设备参数和预算范围');
    expect(wrapper.text()).toContain('优先级');
    expect(wrapper.text()).toContain('紧急');
    expect(wrapper.text()).toContain('补充预算范围和现场设备参数');
    expect(wrapper.text()).toContain('申请时间');
    expect(wrapper.text()).toContain('2026-06-21 09:12');
  });

  it('shows an error state when api-mode loading fails', async () => {
    const workspaceLoader = vi.fn().mockRejectedValue(new Error('接口加载失败'));
    const wrapper = mountWorkspace({
      dataSource: 'api',
      workspaceLoader
    });

    await flushPromises();

    expect(wrapper.text()).toContain('客户工作台加载失败');
    expect(wrapper.text()).toContain('接口加载失败');
  });
});
