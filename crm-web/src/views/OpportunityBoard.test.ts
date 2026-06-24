import { flushPromises, mount } from '@vue/test-utils';
import ElementPlus from 'element-plus';
import { describe, expect, it } from 'vitest';
import OpportunityBoard from './OpportunityBoard.vue';

function mountOpportunityBoard() {
  return mount(OpportunityBoard, {
    global: {
      plugins: [ElementPlus]
    }
  });
}

describe('OpportunityBoard', () => {
  it('opens the stage advance dialog and validates required fields', async () => {
    const wrapper = mountOpportunityBoard();

    await wrapper.get('[data-test="advance-opportunity-201"]').trigger('click');
    await flushPromises();

    expect(wrapper.text()).toContain('推进销售机会');
    expect(wrapper.text()).toContain('中心城水厂加药系统改造项目');
    expect(wrapper.text()).toContain('当前阶段：初步接洽 10%');

    await wrapper.get('[data-test="opportunity-advance-next-action"]').setValue('');
    await wrapper.get('[data-test="submit-opportunity-advance"]').trigger('click');
    await flushPromises();

    expect(wrapper.text()).toContain('请填写下一步动作');
    expect(wrapper.find('[data-test="opportunity-advance-preview"]').exists()).toBe(false);
  });

  it('submits a local pending-save preview for stage advance without changing demo data', async () => {
    const wrapper = mountOpportunityBoard();

    await wrapper.get('[data-test="advance-opportunity-201"]').trigger('click');
    await wrapper.get('[data-test="opportunity-advance-stage"]').setValue('需求确定');
    await wrapper.get('[data-test="opportunity-advance-next-action"]').setValue('约客户确认设备参数和采购预算');
    await wrapper.get('[data-test="opportunity-advance-remark"]').setValue('销售已完成初步接洽，准备进入需求确认。');
    await wrapper.get('[data-test="submit-opportunity-advance"]').trigger('click');
    await flushPromises();

    const preview = wrapper.get('[data-test="opportunity-advance-preview"]').text();
    expect(preview).toContain('本地待保存预览');
    expect(preview).toContain('中心城水厂加药系统改造项目');
    expect(preview).toContain('初步接洽 10%');
    expect(preview).toContain('需求确定');
    expect(preview).toContain('约客户确认设备参数和采购预算');
    expect(preview).toContain('没有请求后端接口');

    expect(wrapper.text()).toContain('初步接洽 10%');
    expect(wrapper.text()).toContain('补充现场设备参数和预算范围');
  });

  it('shows won opportunities as archived and does not offer stage advance', () => {
    const wrapper = mountOpportunityBoard();

    expect(wrapper.text()).toContain('龙城水务备品备件采购');
    expect(wrapper.text()).toContain('已赢单');
    expect(wrapper.find('[data-test="advance-opportunity-205"]').exists()).toBe(false);
  });
});
