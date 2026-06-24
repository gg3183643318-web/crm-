<script setup lang="ts">
import { computed, ref } from 'vue';
import { customersApi, type CustomerActivityCreateRequest } from '../api/customersApi';
import type { ActivityRecordDto } from '../api/customerAdapters';
import { activityRecords, contacts, customers, opportunities } from '../domain/demoData';
import type { ActivityRecord, ActivityType } from '../domain/types';

type ActivitySubmitSource = 'mock' | 'api';

interface ActivityCreateForm {
  customerId: string;
  contactId: string;
  activityType: '' | ActivityType;
  activityTime: string;
  title: string;
  content: string;
  nextFollowTime: string;
  opportunityId: string;
  attachmentNote: string;
}

interface ActivityPreview {
  id?: number;
  customerName: string;
  contactName: string;
  activityType: ActivityType;
  activityTime: string;
  title: string;
  content: string;
  nextFollowTime: string;
  opportunityName: string;
  attachmentNote: string;
  creatorName?: string;
  isApiResult?: boolean;
}

type CreateActivityApi = (customerId: number, request: CustomerActivityCreateRequest) => Promise<ActivityRecordDto>;

const selectedType = ref<ActivityType | '全部'>('全部');
const props = withDefaults(
  defineProps<{
    activitySubmitSource?: ActivitySubmitSource;
    createActivityApi?: CreateActivityApi;
  }>(),
  {
    activitySubmitSource: undefined,
    createActivityApi: undefined
  }
);
const activityTypes: Array<ActivityType | '全部'> = ['全部', '拜访', '电话', '微信', '会议', '来电', '其他'];
const createDialogVisible = ref(false);
const pendingActivityPreview = ref<ActivityPreview | null>(null);
const activityApiError = ref('');

const emptyActivityForm = (): ActivityCreateForm => ({
  customerId: '',
  contactId: '',
  activityType: '',
  activityTime: '',
  title: '',
  content: '',
  nextFollowTime: '',
  opportunityId: '',
  attachmentNote: ''
});

const activityForm = ref<ActivityCreateForm>(emptyActivityForm());
const activityErrors = ref<Partial<Record<'customerId' | 'activityType' | 'activityTime' | 'titleOrContent', string>>>({});

const filteredRecords = computed(() =>
  selectedType.value === '全部'
    ? activityRecords
    : activityRecords.filter((record) => record.activityType === selectedType.value)
);

const availableContacts = computed(() => {
  const customerId = Number(activityForm.value.customerId);
  return customerId ? contacts.filter((contact) => contact.customerId === customerId) : contacts;
});

const availableOpportunities = computed(() => {
  const customerId = Number(activityForm.value.customerId);
  return customerId ? opportunities.filter((opportunity) => opportunity.customerId === customerId) : opportunities;
});

const activityTypeHint = computed(() => {
  if (activityForm.value.activityType === '拜访') return '拜访客户时记录现场沟通、客户反馈和下次跟进。';
  if (activityForm.value.activityType === '电话') return '电话沟通时记录需求、预算、决策链和后续动作。';
  if (activityForm.value.activityType === '微信') return '微信沟通时记录发送资料、客户回复和待确认事项。';
  if (activityForm.value.activityType === '会议') return '会议记录可沉淀参会角色、结论和责任人。';
  if (activityForm.value.activityType === '来电') return '外部来电可先沉淀咨询内容，再关联客户或机会。';
  return '请选择活动类型，当前只生成前端本地待保存预览。';
});

const resolvedActivitySubmitSource = computed<ActivitySubmitSource>(() => {
  if (props.activitySubmitSource) return props.activitySubmitSource;
  return import.meta.env.VITE_CRM_USE_REAL_API === 'true' ? 'api' : 'mock';
});

const activitySubmitDescription = computed(() =>
  resolvedActivitySubmitSource.value === 'api'
    ? '显式真实接口模式：提交后调用后端活动新增接口，不上传附件，不写 demoData.ts。'
    : '默认 mock 模式：提交后只生成前端本地待保存预览。'
);

const activitySubmitButtonLabel = computed(() =>
  resolvedActivitySubmitSource.value === 'api' ? '提交到真实接口' : '生成本地预览'
);

function customerName(record: ActivityRecord) {
  return customers.find((customer) => customer.id === record.customerId)?.customerName ?? '未知客户';
}

function contactNames(record: ActivityRecord) {
  const names = contacts
    .filter((contact) => record.contactIds.includes(contact.id))
    .map((contact) => contact.name);
  return names.length ? names.join('、') : '未关联联系人';
}

function opportunityName(record: ActivityRecord) {
  if (!record.opportunityId) return '未关联机会';
  return opportunities.find((opportunity) => opportunity.id === record.opportunityId)?.opportunityName ?? '未知机会';
}

function formatDateTime(value: string) {
  return value ? value.replace('T', ' ') : '未填写';
}

function openActivityForm() {
  createDialogVisible.value = true;
}

function openActivityFormWithType(activityType: ActivityType) {
  activityForm.value.activityType = activityType;
  openActivityForm();
}

function validateActivityForm() {
  const errors: Partial<Record<'customerId' | 'activityType' | 'activityTime' | 'titleOrContent', string>> = {};

  if (!activityForm.value.customerId) {
    errors.customerId = '请选择客户';
  }

  if (!activityForm.value.activityType) {
    errors.activityType = '请选择活动类型';
  }

  if (!activityForm.value.activityTime) {
    errors.activityTime = '请选择跟进时间';
  }

  if (!activityForm.value.title.trim() && !activityForm.value.content.trim()) {
    errors.titleOrContent = '请填写标题或内容';
  }

  activityErrors.value = errors;
  return Object.keys(errors).length === 0;
}

async function submitActivityForm() {
  if (!validateActivityForm()) return;
  const selectedActivityType = activityForm.value.activityType;
  if (!selectedActivityType) return;

  activityApiError.value = '';
  pendingActivityPreview.value = null;

  if (resolvedActivitySubmitSource.value === 'api') {
    await submitActivityFormToApi(selectedActivityType);
    return;
  }

  submitActivityFormToLocalPreview(selectedActivityType);
}

function submitActivityFormToLocalPreview(selectedActivityType: ActivityType) {
  const customerId = Number(activityForm.value.customerId);
  const contactId = Number(activityForm.value.contactId);
  const opportunityId = Number(activityForm.value.opportunityId);
  const customer = customers.find((item) => item.id === customerId);
  const contact = contacts.find((item) => item.id === contactId);
  const opportunity = opportunities.find((item) => item.id === opportunityId);

  pendingActivityPreview.value = {
    customerName: customer?.customerName ?? '未知客户',
    contactName: contact?.name ?? '未关联联系人',
    activityType: selectedActivityType,
    activityTime: formatDateTime(activityForm.value.activityTime),
    title: activityForm.value.title.trim() || '未填写标题',
    content: activityForm.value.content.trim() || '未填写内容',
    nextFollowTime: formatDateTime(activityForm.value.nextFollowTime),
    opportunityName: opportunity?.opportunityName ?? '未关联机会',
    attachmentNote: activityForm.value.attachmentNote.trim() || '未添加附件占位'
  };
}

async function submitActivityFormToApi(selectedActivityType: ActivityType) {
  const customerId = Number(activityForm.value.customerId);

  try {
    const response = await (props.createActivityApi ?? customersApi.createCustomerActivity)(
      customerId,
      buildCreateActivityRequest(selectedActivityType)
    );
    pendingActivityPreview.value = buildApiActivityPreview(response);
  } catch (error) {
    activityApiError.value = getErrorMessage(error);
  }
}

function buildCreateActivityRequest(selectedActivityType: ActivityType): CustomerActivityCreateRequest {
  const contactId = Number(activityForm.value.contactId);
  const opportunityId = Number(activityForm.value.opportunityId);

  return removeEmptyActivityRequestFields({
    contactIds: contactId ? [contactId] : [],
    activityType: selectedActivityType,
    activityTime: formatDateTime(activityForm.value.activityTime),
    title: activityForm.value.title.trim() || undefined,
    content: activityForm.value.content.trim(),
    nextFollowTime: activityForm.value.nextFollowTime ? formatDateTime(activityForm.value.nextFollowTime) : undefined,
    opportunityId: opportunityId || undefined
  });
}

function removeEmptyActivityRequestFields(request: CustomerActivityCreateRequest): CustomerActivityCreateRequest {
  return Object.fromEntries(
    Object.entries(request).filter(([, value]) => value !== undefined && value !== '')
  ) as CustomerActivityCreateRequest;
}

function buildApiActivityPreview(record: ActivityRecordDto): ActivityPreview {
  const contactNameList = contacts
    .filter((contact) => record.contactIds.includes(contact.id))
    .map((contact) => contact.name);
  const opportunity = opportunities.find((item) => item.id === record.opportunityId);

  return {
    id: record.id,
    customerName: customers.find((item) => item.id === record.customerId)?.customerName ?? '未知客户',
    contactName: contactNameList.length ? contactNameList.join('、') : '未关联联系人',
    activityType: record.activityType as ActivityType,
    activityTime: record.activityTime,
    title: record.title || '未填写标题',
    content: record.content || '未填写内容',
    nextFollowTime: record.nextFollowTime || '未填写',
    opportunityName: opportunity?.opportunityName ?? '未关联机会',
    attachmentNote: '附件上传未接入，本次未上传附件。',
    creatorName: record.creatorName,
    isApiResult: true
  };
}

function getErrorMessage(error: unknown) {
  return error instanceof Error ? error.message : '未知错误';
}

function resetActivityForm() {
  activityForm.value = emptyActivityForm();
  activityErrors.value = {};
  pendingActivityPreview.value = null;
  activityApiError.value = '';
}

function cancelActivityForm() {
  createDialogVisible.value = false;
  resetActivityForm();
}
</script>

<template>
  <section class="module-view">
    <div class="module-header">
      <div>
        <p class="eyebrow">跟进留痕</p>
        <h2>活动记录中心</h2>
        <p class="muted">销售直接记录拜访、电话、微信、会议和来电，不需要每条审批。</p>
      </div>
      <div class="module-actions">
        <el-segmented v-model="selectedType" :options="activityTypes" />
        <el-button type="primary" data-test="open-activity-form" @click="openActivityForm">快速记录</el-button>
      </div>
    </div>

    <section class="two-column-layout">
      <div class="content-band">
        <div class="section-title">
          <strong>跟进时间线</strong>
          <span>{{ filteredRecords.length }} 条</span>
        </div>
        <el-timeline>
          <el-timeline-item
            v-for="record in filteredRecords"
            :key="record.id"
            :timestamp="record.activityTime"
            placement="top"
          >
            <article class="timeline-card">
              <div class="timeline-title">
                <strong>{{ record.title }}</strong>
                <el-tag size="small">{{ record.activityType }}</el-tag>
              </div>
              <p>{{ record.content }}</p>
              <div class="record-meta">
                <span>客户：{{ customerName(record) }}</span>
                <span>联系人：{{ contactNames(record) }}</span>
                <span>机会：{{ opportunityName(record) }}</span>
                <span>创建人：{{ record.creatorName }}</span>
              </div>
            </article>
          </el-timeline-item>
        </el-timeline>
      </div>

      <aside class="side-panel">
        <div class="section-title">
          <strong>记录模板</strong>
          <span>销售常用</span>
        </div>
        <div class="template-list">
          <button type="button" @click="openActivityFormWithType('拜访')">拜访客户，记录沟通内容和下次跟进</button>
          <button type="button" @click="openActivityFormWithType('电话')">电话确认需求、预算、决策链</button>
          <button type="button" @click="openActivityFormWithType('微信')">微信补充资料或发送方案</button>
          <button type="button" @click="openActivityFormWithType('来电')">外部来电咨询，转为客户或机会</button>
        </div>
      </aside>
    </section>

    <el-dialog v-model="createDialogVisible" title="新增活动记录" width="760px" :teleported="false">
      <form
        v-if="createDialogVisible"
        class="activity-create-form"
        data-test="activity-form"
        @submit.prevent="submitActivityForm"
      >
        <section class="activity-form-section">
          <div class="activity-section-heading">
            <strong>跟进对象</strong>
            <span>{{ activitySubmitDescription }} 联系人和机会仍按当前页面数据做本地筛选。</span>
          </div>
          <div class="activity-form-grid">
            <label class="field">
              <span>客户 <em>*</em></span>
              <select v-model="activityForm.customerId" data-test="activity-customer">
                <option value="">请选择客户</option>
                <option v-for="customer in customers" :key="customer.id" :value="String(customer.id)">
                  {{ customer.customerName }}
                </option>
              </select>
              <small v-if="activityErrors.customerId" class="field-error">{{ activityErrors.customerId }}</small>
            </label>

            <label class="field">
              <span>联系人</span>
              <select v-model="activityForm.contactId" data-test="activity-contact">
                <option value="">可选</option>
                <option v-for="contact in availableContacts" :key="contact.id" :value="String(contact.id)">
                  {{ contact.name }}
                </option>
              </select>
            </label>

            <label class="field">
              <span>活动类型 <em>*</em></span>
              <select v-model="activityForm.activityType" data-test="activity-type">
                <option value="">请选择活动类型</option>
                <option v-for="type in activityTypes.filter((type) => type !== '全部')" :key="type" :value="type">
                  {{ type }}
                </option>
              </select>
              <small v-if="activityErrors.activityType" class="field-error">{{ activityErrors.activityType }}</small>
            </label>

            <label class="field">
              <span>跟进时间 <em>*</em></span>
              <input v-model="activityForm.activityTime" data-test="activity-time" type="datetime-local" />
              <small v-if="activityErrors.activityTime" class="field-error">{{ activityErrors.activityTime }}</small>
            </label>
          </div>
          <p class="type-hint" data-test="activity-type-hint">{{ activityTypeHint }}</p>
        </section>

        <section class="activity-form-section">
          <div class="activity-section-heading">
            <strong>跟进内容</strong>
            <span>标题和内容至少填写一项；附件上传本轮不接入真实接口。</span>
          </div>
          <div class="activity-form-grid single-column">
            <label class="field">
              <span>主题/标题</span>
              <input
                v-model="activityForm.title"
                data-test="activity-title"
                type="text"
                placeholder="例如：拜访中心城水厂确认改造计划"
              />
            </label>

            <label class="field">
              <span>内容</span>
              <textarea
                v-model="activityForm.content"
                data-test="activity-content"
                rows="4"
                placeholder="记录沟通内容、客户反馈、下一步方向"
              />
              <small v-if="activityErrors.titleOrContent" class="field-error">
                {{ activityErrors.titleOrContent }}
              </small>
            </label>
          </div>
        </section>

        <section class="activity-form-section">
          <div class="activity-section-heading">
            <strong>后续动作</strong>
          </div>
          <div class="activity-form-grid">
            <label class="field">
              <span>下次跟进时间</span>
              <input
                v-model="activityForm.nextFollowTime"
                data-test="activity-next-follow-time"
                type="datetime-local"
              />
            </label>

            <label class="field">
              <span>关联机会</span>
              <select v-model="activityForm.opportunityId" data-test="activity-opportunity">
                <option value="">可选</option>
                <option v-for="opportunity in availableOpportunities" :key="opportunity.id" :value="String(opportunity.id)">
                  {{ opportunity.opportunityName }}
                </option>
              </select>
            </label>

            <label class="field field-wide">
              <span>附件/图片占位</span>
              <input
                v-model="activityForm.attachmentNote"
                data-test="activity-attachment-note"
                type="text"
                placeholder="例如：现场照片待后端附件接口接入后上传"
              />
            </label>
          </div>
        </section>

        <section v-if="activityApiError" class="activity-error" data-test="activity-api-error">
          活动新增接口请求失败：{{ activityApiError }}
        </section>

        <section
          v-if="pendingActivityPreview"
          class="activity-preview"
          :data-test="pendingActivityPreview.isApiResult ? 'activity-api-result' : 'activity-preview'"
        >
          <div>
            <strong>{{ pendingActivityPreview.isApiResult ? '活动记录创建成功' : '本地待保存预览' }}</strong>
            <span>
              {{
                pendingActivityPreview.isApiResult
                  ? '已调用后端活动新增接口；当前没有写入 demoData.ts，也没有上传附件。'
                  : '当前没有请求后端接口，也没有写入 demoData.ts。'
              }}
            </span>
          </div>
          <dl>
            <div v-if="pendingActivityPreview.id">
              <dt>活动 ID</dt>
              <dd>{{ pendingActivityPreview.id }}</dd>
            </div>
            <div>
              <dt>客户</dt>
              <dd>{{ pendingActivityPreview.customerName }}</dd>
            </div>
            <div>
              <dt>联系人</dt>
              <dd>{{ pendingActivityPreview.contactName }}</dd>
            </div>
            <div>
              <dt>活动类型</dt>
              <dd>{{ pendingActivityPreview.activityType }}</dd>
            </div>
            <div>
              <dt>跟进时间</dt>
              <dd>{{ pendingActivityPreview.activityTime }}</dd>
            </div>
            <div>
              <dt>主题</dt>
              <dd>{{ pendingActivityPreview.title }}</dd>
            </div>
            <div>
              <dt>关联机会</dt>
              <dd>{{ pendingActivityPreview.opportunityName }}</dd>
            </div>
            <div>
              <dt>下次跟进</dt>
              <dd>{{ pendingActivityPreview.nextFollowTime }}</dd>
            </div>
            <div>
              <dt>附件占位</dt>
              <dd>{{ pendingActivityPreview.attachmentNote }}</dd>
            </div>
            <div v-if="pendingActivityPreview.creatorName">
              <dt>创建人</dt>
              <dd>{{ pendingActivityPreview.creatorName }}</dd>
            </div>
            <div class="preview-wide">
              <dt>内容</dt>
              <dd>{{ pendingActivityPreview.content }}</dd>
            </div>
          </dl>
        </section>

        <div class="activity-form-actions">
          <el-button data-test="cancel-activity-form" @click="cancelActivityForm">取消</el-button>
          <el-button data-test="reset-activity-form" @click="resetActivityForm">重置</el-button>
          <el-button type="primary" native-type="submit" data-test="submit-activity-form" @click="submitActivityForm">
            {{ activitySubmitButtonLabel }}
          </el-button>
        </div>
      </form>
    </el-dialog>
  </section>
</template>

<style scoped>
.activity-create-form {
  display: grid;
  gap: 18px;
}

.activity-form-section {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 16px;
}

.activity-section-heading {
  display: grid;
  gap: 4px;
  margin-bottom: 14px;
}

.activity-section-heading strong {
  color: #111827;
  font-size: 15px;
}

.activity-section-heading span,
.type-hint {
  color: #64748b;
  font-size: 13px;
  line-height: 1.5;
}

.activity-form-grid {
  display: grid;
  gap: 14px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.activity-form-grid.single-column {
  grid-template-columns: 1fr;
}

.field {
  display: grid;
  gap: 6px;
  min-width: 0;
}

.field-wide {
  grid-column: 1 / -1;
}

.field span {
  color: #374151;
  font-size: 13px;
  font-weight: 700;
}

.field em {
  color: #dc2626;
  font-style: normal;
}

.field input,
.field select,
.field textarea {
  background: #fff;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  box-sizing: border-box;
  color: #111827;
  font: inherit;
  min-width: 0;
  padding: 9px 10px;
  width: 100%;
}

.field textarea {
  resize: vertical;
}

.field input:focus,
.field select:focus,
.field textarea:focus {
  border-color: #2563eb;
  outline: 2px solid rgba(37, 99, 235, 0.14);
}

.field-error {
  color: #dc2626;
  font-size: 12px;
  line-height: 1.4;
}

.type-hint {
  background: #eff6ff;
  border: 1px solid #bfdbfe;
  border-radius: 8px;
  color: #1e40af;
  margin: 14px 0 0;
  padding: 10px 12px;
}

.activity-preview {
  background: #f8fafc;
  border: 1px solid #bfdbfe;
  border-radius: 8px;
  display: grid;
  gap: 12px;
  padding: 14px;
}

.activity-error {
  background: #fef2f2;
  border: 1px solid #fecaca;
  border-radius: 8px;
  color: #b91c1c;
  font-size: 13px;
  line-height: 1.5;
  padding: 12px 14px;
}

.activity-preview > div {
  display: grid;
  gap: 2px;
}

.activity-preview strong {
  color: #1d4ed8;
  font-size: 15px;
}

.activity-preview span {
  color: #475569;
  font-size: 13px;
}

.activity-preview dl {
  display: grid;
  gap: 10px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  margin: 0;
}

.activity-preview dl div {
  min-width: 0;
}

.activity-preview .preview-wide {
  grid-column: 1 / -1;
}

.activity-preview dt {
  color: #64748b;
  font-size: 12px;
  margin-bottom: 2px;
}

.activity-preview dd {
  color: #111827;
  font-size: 14px;
  margin: 0;
  overflow-wrap: anywhere;
}

.activity-form-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: flex-end;
}

@media (max-width: 720px) {
  .activity-form-grid,
  .activity-preview dl {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 430px) {
  .activity-form-section {
    padding: 12px;
  }

  .activity-form-actions {
    display: grid;
  }
}
</style>
