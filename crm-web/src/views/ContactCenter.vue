<script setup lang="ts">
import { computed, ref } from 'vue';
import { activityRecords, approvals, contacts, customers, opportunities, tasks } from '../domain/demoData';
import { buildCustomerNodeSignals, getRealCustomers } from '../domain/customerGraph';
import type { Contact, Customer } from '../domain/types';

interface ContactCreateForm {
  customerId: string;
  name: string;
  mobile: string;
  wechat: string;
  position: string;
  contactRole: string;
  influenceLevel: Contact['influenceLevel'] | '';
  remark: string;
}

interface ContactCreatePreview extends ContactCreateForm {
  customerName: string;
}

const createDialogVisible = ref(false);
const createContactErrors = ref<Partial<Record<'customerId' | 'name', string>>>({});
const pendingContactPreview = ref<ContactCreatePreview | null>(null);
const createContactForm = ref<ContactCreateForm>(emptyCreateContactForm());

const influenceLevelOptions: NonNullable<Contact['influenceLevel']>[] = [
  '关键决策人',
  '影响人',
  '使用人',
  '信息提供人',
  '未知'
];

const realCustomerOptions = computed(() =>
  getRealCustomers(
    customers,
    buildCustomerNodeSignals({
      customers,
      contacts,
      activities: activityRecords,
      opportunities,
      tasks,
      approvals
    })
  )
);

const contactRows = computed(() =>
  contacts.map((contact) => {
    const customer = customers.find((item) => item.id === contact.customerId);
    const latestActivity = activityRecords
      .filter((activity) => activity.customerId === contact.customerId && activity.contactIds.includes(contact.id))
      .sort((left, right) => right.activityTime.localeCompare(left.activityTime))[0];

    return {
      ...contact,
      customerName: customer?.customerName ?? '未知客户',
      customerType: customer?.customerType ?? '其他',
      ownerName: customer?.ownerName ?? '待分配',
      latestActivityTime: latestActivity?.activityTime ?? '暂无'
    };
  })
);

function emptyCreateContactForm(): ContactCreateForm {
  return {
    customerId: '',
    name: '',
    mobile: '',
    wechat: '',
    position: '',
    contactRole: '',
    influenceLevel: '',
    remark: ''
  };
}

function openCreateContactForm() {
  createDialogVisible.value = true;
}

function validateCreateContactForm() {
  const errors: Partial<Record<'customerId' | 'name', string>> = {};

  if (!createContactForm.value.customerId) {
    errors.customerId = '请选择所属真实客户';
  }

  if (!createContactForm.value.name.trim()) {
    errors.name = '请填写联系人姓名';
  }

  createContactErrors.value = errors;
  return Object.keys(errors).length === 0;
}

function submitCreateContactForm() {
  if (!validateCreateContactForm()) return;

  const customer = customers.find((item) => String(item.id) === createContactForm.value.customerId);
  pendingContactPreview.value = {
    ...createContactForm.value,
    name: createContactForm.value.name.trim(),
    mobile: createContactForm.value.mobile.trim(),
    wechat: createContactForm.value.wechat.trim(),
    position: createContactForm.value.position.trim(),
    contactRole: createContactForm.value.contactRole.trim(),
    remark: createContactForm.value.remark.trim(),
    customerName: customer?.customerName ?? '未知客户'
  };
}

function resetCreateContactForm() {
  createContactForm.value = emptyCreateContactForm();
  createContactErrors.value = {};
  pendingContactPreview.value = null;
}

function cancelCreateContactForm() {
  createDialogVisible.value = false;
  resetCreateContactForm();
}

function primaryContactText(isPrimary: boolean) {
  return isPrimary ? '是' : '否';
}

function customerLabel(customer: Customer) {
  return `${customer.customerName} / ${customer.customerType}`;
}
</script>

<template>
  <section class="module-view contact-center">
    <div class="module-header">
      <div>
        <p class="eyebrow">联系人资产</p>
        <h2>联系人管理</h2>
        <p class="muted">一级入口用于全局查看联系人，客户详情里的联系人 tab 只看当前客户范围。</p>
      </div>
      <div class="module-actions">
        <el-button type="primary" data-test="open-create-contact-form" @click="openCreateContactForm">
          新增联系人
        </el-button>
      </div>
    </div>

    <section class="content-band">
      <div class="section-title">
        <strong>全局联系人列表</strong>
        <span>{{ contactRows.length }} 人</span>
      </div>

      <div class="contact-table-wrap">
        <table class="contact-table">
          <thead>
            <tr>
              <th>联系人姓名</th>
              <th>所属客户</th>
              <th>客户类型</th>
              <th>职务/角色</th>
              <th>手机号</th>
              <th>微信</th>
              <th>影响力</th>
              <th>主联系人</th>
              <th>最近跟进/活动</th>
              <th>负责人</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="contact in contactRows" :key="contact.id">
              <td>{{ contact.name }}</td>
              <td>{{ contact.customerName }}</td>
              <td>{{ contact.customerType }}</td>
              <td>{{ contact.position || contact.contactRole || '未填写' }}</td>
              <td>{{ contact.mobile || contact.phone || '未填写' }}</td>
              <td>{{ contact.wechat || '未填写' }}</td>
              <td>{{ contact.influenceLevel || '未知' }}</td>
              <td>{{ primaryContactText(contact.isPrimary) }}</td>
              <td>{{ contact.latestActivityTime }}</td>
              <td>{{ contact.ownerName }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <el-dialog v-model="createDialogVisible" title="新增联系人" width="720px" :teleported="false">
      <form
        v-if="createDialogVisible"
        class="contact-create-form"
        data-test="create-contact-form"
        @submit.prevent="submitCreateContactForm"
      >
        <section class="form-section">
          <div class="form-section-heading">
            <strong>联系人资料</strong>
            <span>当前仅生成前端本地待保存预览，不请求联系人写接口。</span>
          </div>

          <div class="form-grid">
            <label class="field">
              <span>所属真实客户 <em>*</em></span>
              <select v-model="createContactForm.customerId" data-test="create-contact-customer">
                <option value="">请选择</option>
                <option v-for="customer in realCustomerOptions" :key="customer.id" :value="String(customer.id)">
                  {{ customerLabel(customer) }}
                </option>
              </select>
              <small v-if="createContactErrors.customerId" class="field-error">
                {{ createContactErrors.customerId }}
              </small>
            </label>

            <label class="field">
              <span>姓名 <em>*</em></span>
              <input v-model="createContactForm.name" data-test="create-contact-name" type="text" />
              <small v-if="createContactErrors.name" class="field-error">
                {{ createContactErrors.name }}
              </small>
            </label>

            <label class="field">
              <span>手机号</span>
              <input v-model="createContactForm.mobile" data-test="create-contact-mobile" type="text" />
            </label>

            <label class="field">
              <span>微信</span>
              <input v-model="createContactForm.wechat" data-test="create-contact-wechat" type="text" />
            </label>

            <label class="field">
              <span>职务</span>
              <input v-model="createContactForm.position" data-test="create-contact-position" type="text" />
            </label>

            <label class="field">
              <span>角色</span>
              <input v-model="createContactForm.contactRole" data-test="create-contact-role" type="text" />
            </label>

            <label class="field">
              <span>影响力</span>
              <select v-model="createContactForm.influenceLevel" data-test="create-contact-influence">
                <option value="">请选择</option>
                <option v-for="level in influenceLevelOptions" :key="level" :value="level">{{ level }}</option>
              </select>
            </label>
          </div>

          <label class="field remark-field">
            <span>备注</span>
            <textarea v-model="createContactForm.remark" data-test="create-contact-remark" rows="3" />
          </label>
        </section>

        <section v-if="pendingContactPreview" class="pending-preview" data-test="create-contact-preview">
          <div>
            <strong>本地待保存预览</strong>
            <span>当前仅在前端暂存，没有请求后端接口。</span>
          </div>
          <dl>
            <div>
              <dt>所属客户</dt>
              <dd>{{ pendingContactPreview.customerName }}</dd>
            </div>
            <div>
              <dt>联系人</dt>
              <dd>{{ pendingContactPreview.name }}</dd>
            </div>
            <div>
              <dt>手机号</dt>
              <dd>{{ pendingContactPreview.mobile || '未填写' }}</dd>
            </div>
            <div>
              <dt>微信</dt>
              <dd>{{ pendingContactPreview.wechat || '未填写' }}</dd>
            </div>
            <div>
              <dt>职务/角色</dt>
              <dd>{{ pendingContactPreview.position || pendingContactPreview.contactRole || '未填写' }}</dd>
            </div>
            <div>
              <dt>影响力</dt>
              <dd>{{ pendingContactPreview.influenceLevel || '未知' }}</dd>
            </div>
            <div>
              <dt>备注</dt>
              <dd>{{ pendingContactPreview.remark || '无' }}</dd>
            </div>
          </dl>
        </section>

        <div class="form-actions">
          <el-button data-test="cancel-create-contact-form" @click="cancelCreateContactForm">取消</el-button>
          <el-button data-test="reset-create-contact-form" @click="resetCreateContactForm">重置</el-button>
          <el-button
            type="primary"
            native-type="submit"
            data-test="submit-create-contact-form"
            @click="submitCreateContactForm"
          >
            生成本地预览
          </el-button>
        </div>
      </form>
    </el-dialog>
  </section>
</template>

<style scoped>
.contact-center {
  display: grid;
  gap: 18px;
}

.contact-table-wrap {
  overflow-x: auto;
}

.contact-table {
  border-collapse: collapse;
  min-width: 980px;
  width: 100%;
}

.contact-table th,
.contact-table td {
  border-bottom: 1px solid #e5e7eb;
  color: #334155;
  font-size: 13px;
  line-height: 1.5;
  padding: 11px 10px;
  text-align: left;
  vertical-align: top;
}

.contact-table th {
  background: #f8fafc;
  color: #475569;
  font-weight: 700;
}

.contact-create-form {
  display: grid;
  gap: 18px;
}

.form-section {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 16px;
}

.form-section-heading {
  display: grid;
  gap: 4px;
  margin-bottom: 14px;
}

.form-section-heading strong {
  color: #111827;
  font-size: 15px;
}

.form-section-heading span {
  color: #64748b;
  font-size: 13px;
  line-height: 1.5;
}

.form-grid {
  display: grid;
  gap: 14px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.field {
  display: grid;
  gap: 6px;
  min-width: 0;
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

.remark-field {
  margin-top: 14px;
}

.pending-preview {
  background: #f0fdf4;
  border: 1px solid #bbf7d0;
  border-radius: 8px;
  display: grid;
  gap: 12px;
  padding: 14px;
}

.pending-preview > div {
  display: grid;
  gap: 4px;
}

.pending-preview strong {
  color: #065f46;
  font-size: 15px;
}

.pending-preview span,
.pending-preview dd {
  color: #475569;
  font-size: 13px;
  line-height: 1.5;
}

.pending-preview dl {
  display: grid;
  gap: 10px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  margin: 0;
}

.pending-preview dl div {
  min-width: 0;
}

.pending-preview dt {
  color: #64748b;
  font-size: 12px;
}

.pending-preview dd {
  margin: 2px 0 0;
  overflow-wrap: anywhere;
}

.form-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: flex-end;
}

@media (max-width: 720px) {
  .form-grid,
  .pending-preview dl {
    grid-template-columns: 1fr;
  }

  .form-actions {
    justify-content: flex-start;
  }
}
</style>
