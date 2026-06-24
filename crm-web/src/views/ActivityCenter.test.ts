import { flushPromises, mount } from '@vue/test-utils';
import ElementPlus from 'element-plus';
import { describe, expect, it, vi } from 'vitest';
import ActivityCenter from './ActivityCenter.vue';

function mountActivityCenter(props: Record<string, unknown> = {}) {
  return mount(ActivityCenter, {
    props,
    global: {
      plugins: [ElementPlus]
    }
  });
}

describe('ActivityCenter', () => {
  it('opens the activity creation form and validates required fields', async () => {
    const wrapper = mountActivityCenter();

    await wrapper.get('[data-test="open-activity-form"]').trigger('click');
    await flushPromises();

    expect(wrapper.text()).toContain('新增活动记录');
    expect(wrapper.text()).toContain('客户');
    expect(wrapper.text()).toContain('活动类型');

    await wrapper.get('[data-test="submit-activity-form"]').trigger('click');
    await flushPromises();

    expect(wrapper.text()).toContain('请选择客户');
    expect(wrapper.text()).toContain('请选择活动类型');
    expect(wrapper.text()).toContain('请选择跟进时间');
    expect(wrapper.text()).toContain('请填写标题或内容');
    expect(wrapper.find('[data-test="activity-preview"]').exists()).toBe(false);
  });

  it('submits the activity creation form into a local pending-save preview', async () => {
    const wrapper = mountActivityCenter();

    await wrapper.get('[data-test="open-activity-form"]').trigger('click');
    await wrapper.get('[data-test="activity-customer"]').setValue('3');
    await wrapper.get('[data-test="activity-contact"]').setValue('101');
    await wrapper.get('[data-test="activity-type"]').setValue('拜访');
    await wrapper.get('[data-test="activity-time"]').setValue('2026-06-23T09:30');
    await wrapper.get('[data-test="activity-title"]').setValue('拜访中心城水厂确认改造计划');
    await wrapper.get('[data-test="activity-content"]').setValue('与徐部长沟通设备运行情况，客户希望先看同类案例。');
    await wrapper.get('[data-test="activity-next-follow-time"]').setValue('2026-06-30T10:00');
    await wrapper.get('[data-test="activity-opportunity"]').setValue('201');
    await wrapper.get('[data-test="activity-attachment-note"]').setValue('现场照片待后端附件接口接入后上传。');

    await wrapper.get('[data-test="submit-activity-form"]').trigger('click');
    await flushPromises();

    const preview = wrapper.get('[data-test="activity-preview"]').text();
    expect(preview).toContain('本地待保存预览');
    expect(preview).toContain('中心城水厂');
    expect(preview).toContain('徐耀琳');
    expect(preview).toContain('拜访');
    expect(preview).toContain('2026-06-23 09:30');
    expect(preview).toContain('拜访中心城水厂确认改造计划');
    expect(preview).toContain('中心城水厂加药系统改造项目');
    expect(preview).toContain('现场照片待后端附件接口接入后上传。');
    expect(preview).toContain('没有请求后端接口');
  });

  it('keeps the activity creation form on local preview by default', async () => {
    const createActivityApi = vi.fn().mockResolvedValue({
      id: 900301,
      customerId: 3,
      contactIds: [101],
      title: '后端不应被默认调用',
      activityType: '拜访',
      activityTime: '2026-06-23 09:30',
      content: '默认 mock 模式不请求后端。',
      creatorName: '系统默认用户'
    });
    const wrapper = mountActivityCenter({ createActivityApi });

    await wrapper.get('[data-test="open-activity-form"]').trigger('click');
    await wrapper.get('[data-test="activity-customer"]').setValue('3');
    await wrapper.get('[data-test="activity-type"]').setValue('电话');
    await wrapper.get('[data-test="activity-time"]').setValue('2026-06-23T09:30');
    await wrapper.get('[data-test="activity-content"]').setValue('默认 mock 模式只生成本地预览。');

    await wrapper.get('[data-test="submit-activity-form"]').trigger('click');
    await flushPromises();

    expect(createActivityApi).not.toHaveBeenCalled();
    expect(wrapper.get('[data-test="activity-preview"]').text()).toContain('本地待保存预览');
  });

  it('creates an activity through the real API in explicit api mode and shows the returned summary', async () => {
    const createActivityApi = vi.fn().mockResolvedValue({
      id: 900301,
      customerId: 3,
      contactIds: [101],
      opportunityId: 201,
      title: '拜访中心城水厂确认改造计划',
      activityType: '拜访',
      activityTime: '2026-06-23 09:30',
      content: '与徐耀琳沟通设备运行情况，客户希望先看同类案例。',
      nextFollowTime: '2026-06-30 10:00',
      creatorName: '系统默认用户'
    });
    const wrapper = mountActivityCenter({ activitySubmitSource: 'api', createActivityApi });

    await wrapper.get('[data-test="open-activity-form"]').trigger('click');
    await wrapper.get('[data-test="activity-customer"]').setValue('3');
    await wrapper.get('[data-test="activity-contact"]').setValue('101');
    await wrapper.get('[data-test="activity-type"]').setValue('拜访');
    await wrapper.get('[data-test="activity-time"]').setValue('2026-06-23T09:30');
    await wrapper.get('[data-test="activity-title"]').setValue('拜访中心城水厂确认改造计划');
    await wrapper.get('[data-test="activity-content"]').setValue('与徐耀琳沟通设备运行情况，客户希望先看同类案例。');
    await wrapper.get('[data-test="activity-next-follow-time"]').setValue('2026-06-30T10:00');
    await wrapper.get('[data-test="activity-opportunity"]').setValue('201');

    await wrapper.get('[data-test="submit-activity-form"]').trigger('click');
    await flushPromises();

    expect(createActivityApi).toHaveBeenCalledWith(3, {
      contactIds: [101],
      activityType: '拜访',
      activityTime: '2026-06-23 09:30',
      title: '拜访中心城水厂确认改造计划',
      content: '与徐耀琳沟通设备运行情况，客户希望先看同类案例。',
      nextFollowTime: '2026-06-30 10:00',
      opportunityId: 201
    });

    const result = wrapper.get('[data-test="activity-api-result"]').text();
    expect(result).toContain('活动记录创建成功');
    expect(result).toContain('900301');
    expect(result).toContain('拜访中心城水厂确认改造计划');
    expect(result).toContain('系统默认用户');
    expect(result).toContain('没有写入 demoData.ts');
  });

  it('shows readable API validation and request failure errors while keeping user input editable', async () => {
    const createActivityApi = vi
      .fn()
      .mockRejectedValueOnce(new Error('联系人不属于当前客户'))
      .mockRejectedValueOnce(new Error('活动新增接口请求失败'));
    const wrapper = mountActivityCenter({ activitySubmitSource: 'api', createActivityApi });

    await wrapper.get('[data-test="open-activity-form"]').trigger('click');
    await wrapper.get('[data-test="activity-customer"]').setValue('3');
    await wrapper.get('[data-test="activity-contact"]').setValue('101');
    await wrapper.get('[data-test="activity-type"]').setValue('拜访');
    await wrapper.get('[data-test="activity-time"]').setValue('2026-06-23T09:30');
    await wrapper.get('[data-test="activity-title"]').setValue('拜访中心城水厂确认改造计划');
    await wrapper.get('[data-test="activity-content"]').setValue('与徐耀琳沟通设备运行情况。');

    await wrapper.get('[data-test="submit-activity-form"]').trigger('click');
    await flushPromises();

    expect(wrapper.get('[data-test="activity-api-error"]').text()).toContain('联系人不属于当前客户');
    expect((wrapper.get('[data-test="activity-title"]').element as HTMLInputElement).value).toBe('拜访中心城水厂确认改造计划');

    await wrapper.get('[data-test="submit-activity-form"]').trigger('click');
    await flushPromises();

    expect(wrapper.get('[data-test="activity-api-error"]').text()).toContain('活动新增接口请求失败');
    expect(wrapper.find('[data-test="activity-api-result"]').exists()).toBe(false);
  });

  it('resets and closes the activity creation form without saving', async () => {
    const wrapper = mountActivityCenter();

    await wrapper.get('[data-test="open-activity-form"]').trigger('click');
    await wrapper.get('[data-test="activity-title"]').setValue('临时活动记录');
    await wrapper.get('[data-test="reset-activity-form"]').trigger('click');
    await flushPromises();

    expect((wrapper.get('[data-test="activity-title"]').element as HTMLInputElement).value).toBe('');

    await wrapper.get('[data-test="cancel-activity-form"]').trigger('click');
    await flushPromises();

    expect(wrapper.find('[data-test="activity-form"]').exists()).toBe(false);
    expect(wrapper.text()).not.toContain('临时活动记录');
  });

  it('switches activity types inside the creation form', async () => {
    const wrapper = mountActivityCenter();

    await wrapper.get('[data-test="open-activity-form"]').trigger('click');
    await wrapper.get('[data-test="activity-type"]').setValue('电话');
    await flushPromises();

    expect(wrapper.get('[data-test="activity-type-hint"]').text()).toContain('电话沟通');

    await wrapper.get('[data-test="activity-type"]').setValue('微信');
    await flushPromises();

    expect(wrapper.get('[data-test="activity-type-hint"]').text()).toContain('微信沟通');
  });
});
