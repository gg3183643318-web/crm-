import { flushPromises, mount } from '@vue/test-utils';
import ElementPlus from 'element-plus';
import { describe, expect, it } from 'vitest';
import PublicPool from './PublicPool.vue';

function mountPublicPool() {
  return mount(PublicPool, {
    global: {
      plugins: [ElementPlus]
    }
  });
}

describe('PublicPool', () => {
  it('opens claim request dialog, validates required fields, and creates a local preview', async () => {
    const wrapper = mountPublicPool();

    await wrapper.get('[data-test="open-claim-dialog"]').trigger('click');
    await flushPromises();

    expect(wrapper.text()).toContain('领取申请');

    await wrapper.get('[data-test="submit-claim-request"]').trigger('click');
    await flushPromises();

    expect(wrapper.text()).toContain('请选择公海客户');
    expect(wrapper.text()).toContain('请填写申请理由');

    await wrapper.get('[data-test="claim-customer"]').setValue('5');
    await wrapper.get('[data-test="claim-applicant"]').setValue('肖又兵');
    await wrapper.get('[data-test="claim-reason"]').setValue('近期已和横岗水司重新建立联系，申请继续跟进。');
    await wrapper.get('[data-test="submit-claim-request"]').trigger('click');
    await flushPromises();

    const preview = wrapper.get('[data-test="pool-action-preview"]').text();
    expect(preview).toContain('本地处理预览');
    expect(preview).toContain('领取申请');
    expect(preview).toContain('横岗水司');
    expect(preview).toContain('肖又兵');
    expect(preview).toContain('近期已和横岗水司重新建立联系');
    expect(preview).toContain('没有请求后端接口');
  });

  it('opens assignment dialog and creates a local assignment preview', async () => {
    const wrapper = mountPublicPool();

    await wrapper.get('[data-test="open-assign-dialog"]').trigger('click');
    await flushPromises();

    expect(wrapper.text()).toContain('主管分配');

    await wrapper.get('[data-test="assign-customer"]').setValue('6');
    await wrapper.get('[data-test="assign-owner"]').setValue('侯志刚');
    await wrapper.get('[data-test="assign-reason"]').setValue('原销售离职，分配给侯志刚继续维护。');
    await wrapper.get('[data-test="submit-assign-request"]').trigger('click');
    await flushPromises();

    const preview = wrapper.get('[data-test="pool-action-preview"]').text();
    expect(preview).toContain('主管分配');
    expect(preview).toContain('荷坳水厂');
    expect(preview).toContain('侯志刚');
    expect(preview).toContain('原销售离职');
    expect(wrapper.text()).toContain('本地待同步');
  });

  it('resets and closes pool dialogs without keeping stale input', async () => {
    const wrapper = mountPublicPool();

    await wrapper.get('[data-test="open-claim-dialog"]').trigger('click');
    await wrapper.get('[data-test="claim-reason"]').setValue('临时申请理由');
    await wrapper.get('[data-test="cancel-claim-request"]').trigger('click');
    await flushPromises();

    expect(wrapper.find('[data-test="claim-form"]').exists()).toBe(false);

    await wrapper.get('[data-test="open-claim-dialog"]').trigger('click');
    await flushPromises();

    expect((wrapper.get('[data-test="claim-reason"]').element as HTMLTextAreaElement).value).toBe('');
  });
});
