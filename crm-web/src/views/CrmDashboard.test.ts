import { flushPromises, mount } from '@vue/test-utils';
import ElementPlus from 'element-plus';
import { describe, expect, it, vi } from 'vitest';
import CrmDashboard from './CrmDashboard.vue';

function mountDashboard(props: Record<string, unknown> = {}) {
  return mount(CrmDashboard, {
    props,
    global: {
      plugins: [ElementPlus]
    }
  });
}

describe('CrmDashboard', () => {
  it('switches between customer, opportunity, activity, approval, and public pool modules', async () => {
    const wrapper = mountDashboard();

    await flushPromises();

    expect(wrapper.text()).toContain('客户关系管理工作台');
    expect(wrapper.text()).toContain('客户层级');

    await wrapper.get('[data-test="nav-opportunities"]').trigger('click');
    expect(wrapper.text()).toContain('销售机会看板');
    expect(wrapper.text()).toContain('初步接洽 10%');

    await wrapper.get('[data-test="nav-activities"]').trigger('click');
    expect(wrapper.text()).toContain('活动记录中心');
    expect(wrapper.text()).toContain('快速记录');

    await wrapper.get('[data-test="nav-approvals"]').trigger('click');
    expect(wrapper.text()).toContain('任务与审批');
    expect(wrapper.text()).toContain('客户持有上限');

    await wrapper.get('[data-test="nav-public-pool"]').trigger('click');
    expect(wrapper.text()).toContain('客户公海池');
    expect(wrapper.text()).toContain('待分配客户');
  });

  it('shows contacts as a first-level module after the customer workspace', async () => {
    const wrapper = mountDashboard();

    await flushPromises();

    const navButtons = wrapper.findAll('.nav-list button').map((button) => button.text());
    expect(navButtons.slice(0, 2)).toEqual(['客户工作台', '联系人']);

    await wrapper.get('[data-test="nav-contacts"]').trigger('click');
    await flushPromises();

    expect(wrapper.text()).toContain('联系人管理');
    expect(wrapper.text()).toContain('中心城水厂');
    expect(wrapper.text()).toContain('徐耀琳');
    expect(wrapper.text()).toContain('许龙');
    expect(wrapper.text()).toContain('邓海波');
    expect(wrapper.text()).toContain('影响人');
    expect(wrapper.text()).toContain('关键决策人');
  });

  it('creates a local pending-save contact preview without calling a backend write api', async () => {
    const wrapper = mountDashboard();

    await wrapper.get('[data-test="nav-contacts"]').trigger('click');
    await wrapper.get('[data-test="open-create-contact-form"]').trigger('click');
    await flushPromises();

    expect(wrapper.text()).toContain('新增联系人');

    await wrapper.get('[data-test="submit-create-contact-form"]').trigger('click');
    await flushPromises();

    expect(wrapper.text()).toContain('请选择所属真实客户');
    expect(wrapper.text()).toContain('请填写联系人姓名');

    await wrapper.get('[data-test="create-contact-customer"]').setValue('3');
    await wrapper.get('[data-test="create-contact-name"]').setValue('周工');
    await wrapper.get('[data-test="create-contact-mobile"]').setValue('13822223333');
    await wrapper.get('[data-test="create-contact-wechat"]').setValue('zhou-water');
    await wrapper.get('[data-test="create-contact-position"]').setValue('设备主管');
    await wrapper.get('[data-test="create-contact-influence"]').setValue('影响人');
    await wrapper.get('[data-test="create-contact-remark"]').setValue('前端本地预览，后端联系人写接口未接入。');
    await wrapper.get('[data-test="submit-create-contact-form"]').trigger('click');
    await flushPromises();

    const preview = wrapper.get('[data-test="create-contact-preview"]').text();
    expect(preview).toContain('本地待保存预览');
    expect(preview).toContain('中心城水厂');
    expect(preview).toContain('周工');
    expect(preview).toContain('13822223333');
    expect(preview).toContain('zhou-water');
    expect(preview).toContain('设备主管');
    expect(preview).toContain('影响人');
    expect(preview).toContain('没有请求后端接口');
  });

  it('counts current mock customers that have direct business interaction evidence', async () => {
    const wrapper = mountDashboard();

    await flushPromises();

    const customerStat = wrapper
      .findAll('.stat-card')
      .find((card) => card.text().includes('客户'))!
      .text();
    expect(customerStat).toContain('8');
  });

  it('opens the customer creation form and validates required fields', async () => {
    const wrapper = mountDashboard();

    await wrapper.get('[data-test="open-create-customer-form"]').trigger('click');
    await flushPromises();

    expect(wrapper.text()).toContain('新建客户');
    expect(wrapper.text()).toContain('客户名称');
    expect(wrapper.text()).toContain('客户类型');

    await wrapper.get('[data-test="submit-create-customer-form"]').trigger('click');
    await flushPromises();

    expect(wrapper.text()).toContain('请填写客户名称');
    expect(wrapper.text()).toContain('请选择客户类型');
    expect(wrapper.text()).not.toContain('本地待保存预览');
  });

  it('submits the customer creation form into a local pending-save preview', async () => {
    const wrapper = mountDashboard();

    await wrapper.get('[data-test="open-create-customer-form"]').trigger('click');
    await wrapper.get('[data-test="create-customer-name"]').setValue('武汉新水务公司');
    await wrapper.get('[data-test="create-customer-short-name"]').setValue('武汉新水务');
    await wrapper.get('[data-test="create-customer-type"]').setValue('公司');
    await wrapper.get('[data-test="create-parent-customer"]').setValue('龙岗水务集团');
    await wrapper.get('[data-test="create-mobile"]').setValue('13811112222');
    await wrapper.get('[data-test="create-credit-code"]').setValue('91420100MANEWCUSTOMER');
    await wrapper.get('[data-test="create-owner-name"]').setValue('李敏');
    await wrapper.get('[data-test="create-customer-source"]').setValue('销售自拓');
    await wrapper.get('[data-test="create-customer-status"]').setValue('正常');
    await wrapper.get('[data-test="create-company-wechat"]').setValue('wuhan-new-office');
    await wrapper.get('[data-test="create-enterprise-wechat"]').setValue('武汉新水务企微');
    await wrapper.get('[data-test="create-customer-group-wechat"]').setValue('武汉新水务客户群');
    await wrapper.get('[data-test="create-official-account"]').setValue('武汉新水务公众号');
    await wrapper.get('[data-test="create-industry"]').setValue('水务/环保');
    await wrapper.get('[data-test="create-address"]').setValue('武汉市江岸区示例路 8 号');
    await wrapper.get('[data-test="create-remark"]').setValue('前端原型本地预览，不请求后端。');

    await wrapper.get('[data-test="submit-create-customer-form"]').trigger('click');
    await flushPromises();

    expect(wrapper.text()).toContain('本地待保存预览');
    expect(wrapper.text()).toContain('武汉新水务公司');
    expect(wrapper.text()).toContain('武汉新水务');
    expect(wrapper.text()).toContain('公司');
    expect(wrapper.text()).toContain('龙岗水务集团');
    expect(wrapper.text()).toContain('13811112222');
    expect(wrapper.text()).toContain('91420100MANEWCUSTOMER');
    expect(wrapper.text()).toContain('wuhan-new-office');
    expect(wrapper.text()).toContain('前端原型本地预览，不请求后端。');
    expect(wrapper.text()).toContain('当前仅在前端暂存');
  });

  it('shows strong duplicate hints in the customer creation form', async () => {
    const wrapper = mountDashboard();

    await wrapper.get('[data-test="open-create-customer-form"]').trigger('click');
    await wrapper.get('[data-test="create-customer-name"]').setValue('中心城水厂');
    await wrapper.get('[data-test="create-customer-type"]').setValue('水厂');
    await wrapper.get('[data-test="create-parent-customer"]').setValue('龙城水务');
    await wrapper.get('[data-test="create-mobile"]').setValue('13713917218');
    await wrapper.get('[data-test="run-duplicate-check"]').trigger('click');
    await flushPromises();

    const result = wrapper.get('[data-test="duplicate-check-result"]').text();
    expect(result).toContain('疑似重复客户');
    expect(result).toContain('强重复');
    expect(result).toContain('中心城水厂');
    expect(result).toContain('客户名称 + 上级客户');
    expect(result).toContain('联系人手机号');
    expect(result).toContain('负责人：侯志刚');
    expect(result).toContain('状态：正常');
    expect(result).toContain('建议优先更新已有客户');
  });

  it('keeps the duplicate-check button on local mock logic by default', async () => {
    const duplicateCheckApi = vi.fn().mockResolvedValue({
      hasStrongDuplicate: true,
      hasWeakDuplicate: false,
      matches: [{ customerId: 3, customerName: '中心城水厂', duplicateLevel: 'STRONG' }]
    });
    const wrapper = mountDashboard({ duplicateCheckApi });

    await wrapper.get('[data-test="open-create-customer-form"]').trigger('click');
    await wrapper.get('[data-test="create-customer-name"]').setValue('全新水务客户');
    await wrapper.get('[data-test="create-customer-type"]').setValue('公司');
    await wrapper.get('[data-test="run-duplicate-check"]').trigger('click');
    await flushPromises();

    expect(duplicateCheckApi).not.toHaveBeenCalled();
    expect(wrapper.get('[data-test="duplicate-check-result"]').text()).toContain('未发现重复');
  });

  it('uses the real duplicate-check API in explicit api mode and displays a strong duplicate', async () => {
    const duplicateCheckApi = vi.fn().mockResolvedValue({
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
    });
    const wrapper = mountDashboard({ duplicateCheckSource: 'api', duplicateCheckApi });

    await wrapper.get('[data-test="open-create-customer-form"]').trigger('click');
    await wrapper.get('[data-test="create-customer-name"]').setValue('中心城水厂');
    await wrapper.get('[data-test="create-customer-type"]').setValue('水厂');
    await wrapper.get('[data-test="create-parent-customer"]').setValue('龙城水务');
    await wrapper.get('[data-test="create-mobile"]').setValue('13713917218');
    await wrapper.get('[data-test="create-credit-code"]').setValue('91440300QA');
    await wrapper.get('[data-test="create-customer-short-name"]').setValue('中心');
    await wrapper.get('[data-test="run-duplicate-check"]').trigger('click');
    await flushPromises();

    expect(duplicateCheckApi).toHaveBeenCalledWith({
      customerName: '中心城水厂',
      parentCustomerName: '龙城水务',
      mobile: '13713917218',
      contactMobile: '13713917218',
      unifiedSocialCreditCode: '91440300QA',
      customerShortName: '中心'
    });
    const result = wrapper.get('[data-test="duplicate-check-result"]').text();
    expect(result).toContain('真实接口查重');
    expect(result).toContain('强重复');
    expect(result).toContain('中心城水厂');
    expect(result).toContain('客户名称与上级客户重复');
    expect(result).toContain('负责人：侯志刚');
    expect(result).toContain('建议优先更新已有客户');
  });

  it('renders weak duplicate, validation error, no duplicate, and request failure states from api mode', async () => {
    const duplicateCheckApi = vi
      .fn()
      .mockResolvedValueOnce({
        hasStrongDuplicate: false,
        hasWeakDuplicate: true,
        matches: [
          {
            customerId: 3,
            customerName: '中心城水厂',
            duplicateLevel: 'WEAK',
            matchReasons: ['客户简称相似'],
            recommendedAction: 'WARN_ONLY',
            confidence: 60
          }
        ]
      })
      .mockResolvedValueOnce({
        hasStrongDuplicate: false,
        hasWeakDuplicate: false,
        matches: [
          {
            customerId: 0,
            customerName: '',
            duplicateLevel: 'ERROR',
            matchReasons: ['请至少提供客户名称+上级客户、联系人手机号、统一社会信用代码或客户简称之一'],
            recommendedAction: 'COMPLETE_REQUIRED_FIELDS',
            confidence: 0
          }
        ]
      })
      .mockResolvedValueOnce({
        hasStrongDuplicate: false,
        hasWeakDuplicate: false,
        matches: []
      })
      .mockRejectedValueOnce(new Error('后端查重服务暂不可用'));
    const wrapper = mountDashboard({ duplicateCheckSource: 'api', duplicateCheckApi });

    await wrapper.get('[data-test="open-create-customer-form"]').trigger('click');
    await wrapper.get('[data-test="create-customer-short-name"]').setValue('中心');
    await wrapper.get('[data-test="run-duplicate-check"]').trigger('click');
    await flushPromises();
    expect(wrapper.get('[data-test="duplicate-check-result"]').text()).toContain('弱匹配');
    expect(wrapper.get('[data-test="duplicate-check-result"]').text()).toContain('客户简称相似');

    await wrapper.get('[data-test="create-customer-short-name"]').setValue('');
    await wrapper.get('[data-test="run-duplicate-check"]').trigger('click');
    await flushPromises();
    expect(wrapper.get('[data-test="duplicate-check-result"]').text()).toContain('缺字段');
    expect(wrapper.get('[data-test="duplicate-check-result"]').text()).toContain('请至少提供客户名称');

    await wrapper.get('[data-test="create-customer-name"]').setValue('全新水务客户');
    await wrapper.get('[data-test="run-duplicate-check"]').trigger('click');
    await flushPromises();
    expect(wrapper.get('[data-test="duplicate-check-result"]').text()).toContain('未发现重复');

    await wrapper.get('[data-test="run-duplicate-check"]').trigger('click');
    await flushPromises();
    expect(wrapper.get('[data-test="duplicate-check-result"]').text()).toContain('真实查重接口请求失败');
    expect(wrapper.get('[data-test="duplicate-check-result"]').text()).toContain('后端查重服务暂不可用');
    expect(wrapper.find('[data-test="create-customer-name"]').exists()).toBe(true);
  });

  it('allows no-duplicate customers to continue into the local preview', async () => {
    const wrapper = mountDashboard();

    await wrapper.get('[data-test="open-create-customer-form"]').trigger('click');
    await wrapper.get('[data-test="create-customer-name"]').setValue('全新水务客户');
    await wrapper.get('[data-test="create-customer-type"]').setValue('公司');
    await wrapper.get('[data-test="run-duplicate-check"]').trigger('click');
    await flushPromises();

    expect(wrapper.get('[data-test="duplicate-check-result"]').text()).toContain('未发现重复');

    await wrapper.get('[data-test="duplicate-action-continue"]').trigger('click');
    await wrapper.get('[data-test="submit-create-customer-form"]').trigger('click');
    await flushPromises();

    expect(wrapper.text()).toContain('本地待保存预览');
    expect(wrapper.text()).toContain('处理动作');
    expect(wrapper.text()).toContain('继续创建');
    expect(wrapper.text()).toContain('全新水务客户');
  });

  it('shows weak duplicate hints from customer short name matches', async () => {
    const wrapper = mountDashboard();

    await wrapper.get('[data-test="open-create-customer-form"]').trigger('click');
    await wrapper.get('[data-test="create-customer-name"]').setValue('武汉项目客户');
    await wrapper.get('[data-test="create-customer-short-name"]').setValue('武汉水务');
    await wrapper.get('[data-test="create-customer-type"]').setValue('公司');
    await wrapper.get('[data-test="run-duplicate-check"]').trigger('click');
    await flushPromises();

    const result = wrapper.get('[data-test="duplicate-check-result"]').text();
    expect(result).toContain('弱匹配');
    expect(result).toContain('客户简称相似');
    expect(result).toContain('武汉某水务公司');
    expect(result).toContain('建议人工确认后再继续');
  });

  it('tracks duplicate action choices without writing mock data', async () => {
    const wrapper = mountDashboard();

    await wrapper.get('[data-test="open-create-customer-form"]').trigger('click');
    await wrapper.get('[data-test="create-customer-name"]').setValue('中心城水厂');
    await wrapper.get('[data-test="create-customer-type"]').setValue('水厂');
    await wrapper.get('[data-test="create-parent-customer"]').setValue('龙城水务');
    await wrapper.get('[data-test="run-duplicate-check"]').trigger('click');
    await flushPromises();

    await wrapper.get('[data-test="duplicate-action-update"]').trigger('click');
    await wrapper.get('[data-test="submit-create-customer-form"]').trigger('click');
    await flushPromises();

    expect(wrapper.get('[data-test="create-customer-preview"]').text()).toContain('更新已有客户');

    await wrapper.get('[data-test="duplicate-action-skip"]').trigger('click');
    await wrapper.get('[data-test="submit-create-customer-form"]').trigger('click');
    await flushPromises();

    expect(wrapper.text()).toContain('已选择跳过本次创建');
    expect(wrapper.find('[data-test="create-customer-preview"]').exists()).toBe(false);
  });

  it('keeps Excel import duplicate hints aligned with the local duplicate-check rules', async () => {
    const wrapper = mountDashboard();

    await wrapper.get('[data-test="open-import-preview"]').trigger('click');
    await wrapper.get('[data-test="load-import-sample"]').trigger('click');
    await flushPromises();

    const panel = wrapper.get('[data-test="import-preview-panel"]').text();
    expect(panel).toContain('本地查重规则');
    expect(panel).toContain('客户名称 + 上级客户');
    expect(panel).toContain('手机号');
    expect(panel).toContain('统一社会信用代码');
    expect(panel).toContain('疑似重复客户');
  });

  it('resets the customer creation form and closes it without saving', async () => {
    const wrapper = mountDashboard();

    await wrapper.get('[data-test="open-create-customer-form"]').trigger('click');
    await wrapper.get('[data-test="create-customer-name"]').setValue('临时客户');
    await wrapper.get('[data-test="reset-create-customer-form"]').trigger('click');
    await flushPromises();

    expect((wrapper.get('[data-test="create-customer-name"]').element as HTMLInputElement).value).toBe('');

    await wrapper.get('[data-test="cancel-create-customer-form"]').trigger('click');
    await flushPromises();

    expect(wrapper.find('[data-test="create-customer-form"]').exists()).toBe(false);
    expect(wrapper.text()).not.toContain('临时客户');
  });

  it('opens the Excel import preview and loads sample validation rows', async () => {
    const wrapper = mountDashboard();

    await wrapper.get('[data-test="open-import-preview"]').trigger('click');
    await flushPromises();

    const panel = () => wrapper.get('[data-test="import-preview-panel"]');

    expect(wrapper.text()).toContain('Excel 导入预览');
    expect(panel().text()).toContain('加载示例数据');
    expect(panel().text()).toContain('待创建0');

    await wrapper.get('[data-test="load-import-sample"]').trigger('click');
    await flushPromises();

    expect(panel().text()).toContain('中心城水厂');
    expect(panel().text()).toContain('武汉某水务公司');
    expect(panel().text()).toContain('疑似重复客户');
    expect(panel().text()).toContain('手机号与已有联系人重复');
    expect(panel().text()).toContain('客户名称缺失');
    expect(panel().text()).toContain('待创建1');
    expect(panel().text()).toContain('待更新1');
    expect(panel().text()).toContain('跳过1');
    expect(panel().text()).toContain('错误1');
  });

  it('updates Excel import summary when row action changes', async () => {
    const wrapper = mountDashboard();

    await wrapper.get('[data-test="open-import-preview"]').trigger('click');
    await wrapper.get('[data-test="load-import-sample"]').trigger('click');
    await flushPromises();

    await wrapper.get('[data-test="import-action-1"]').setValue('skip');
    await flushPromises();

    const panelText = wrapper.get('[data-test="import-preview-panel"]').text();
    expect(panelText).toContain('待创建0');
    expect(panelText).toContain('待更新1');
    expect(panelText).toContain('跳过2');
    expect(panelText).toContain('错误1');
  });

  it('resets and closes the Excel import preview without saving', async () => {
    const wrapper = mountDashboard();

    await wrapper.get('[data-test="open-import-preview"]').trigger('click');
    await wrapper.get('[data-test="load-import-sample"]').trigger('click');
    await flushPromises();

    expect(wrapper.get('[data-test="import-preview-panel"]').text()).toContain('武汉某水务公司');

    await wrapper.get('[data-test="reset-import-preview"]').trigger('click');
    await flushPromises();

    expect(wrapper.get('[data-test="import-preview-panel"]').text()).not.toContain('武汉某水务公司');
    expect(wrapper.get('[data-test="import-preview-panel"]').text()).toContain('待创建0');

    await wrapper.get('[data-test="close-import-preview"]').trigger('click');
    await flushPromises();

    expect(wrapper.find('[data-test="import-preview-panel"]').exists()).toBe(false);
  });
});
