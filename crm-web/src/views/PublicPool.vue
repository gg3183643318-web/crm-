<script setup lang="ts">
import { computed, ref } from 'vue';
import { activityRecords, approvals, contacts, customers, opportunities, tasks } from '../domain/demoData';
import { getPublicPoolCustomers } from '../domain/crmMetrics';
import { buildCustomerNodeSignals } from '../domain/customerGraph';
import type { Customer } from '../domain/types';

interface ClaimForm {
  customerId: string;
  applicantName: string;
  reason: string;
}

interface AssignForm {
  customerId: string;
  ownerName: string;
  reason: string;
}

interface PoolActionPreview {
  actionType: '领取申请' | '主管分配';
  customerName: string;
  operatorName: string;
  reason: string;
  status: string;
}

const customerNodeSignals = buildCustomerNodeSignals({
  customers,
  contacts,
  activities: activityRecords,
  opportunities,
  tasks,
  approvals
});
const poolCustomers = computed(() => getPublicPoolCustomers(customers, customerNodeSignals));
const pendingPoolApprovals = computed(() =>
  approvals.filter((approval) => approval.status === '待审批' && ['领取公海客户', '离职客户分配'].includes(approval.approvalType))
);
const claimDialogVisible = ref(false);
const assignDialogVisible = ref(false);
const claimForm = ref<ClaimForm>(emptyClaimForm());
const assignForm = ref<AssignForm>(emptyAssignForm());
const claimErrors = ref<Partial<Record<'customerId' | 'reason', string>>>({});
const assignErrors = ref<Partial<Record<'customerId' | 'ownerName', string>>>({});
const poolActionPreview = ref<PoolActionPreview | null>(null);
const ownerOptions = ['侯志刚', '肖又兵', '李敏', '销售主管'];

function emptyClaimForm(): ClaimForm {
  return {
    customerId: '',
    applicantName: '肖又兵',
    reason: ''
  };
}

function emptyAssignForm(): AssignForm {
  return {
    customerId: '',
    ownerName: '侯志刚',
    reason: ''
  };
}

function contactCount(customer: Customer) {
  return contacts.filter((contact) => contact.customerId === customer.id).length;
}

function statusType(customer: Customer) {
  if (customer.status === '公海') return 'warning';
  if (customer.status === '待分配') return 'info';
  return '';
}

function openClaimDialog() {
  claimDialogVisible.value = true;
}

function openAssignDialog() {
  assignDialogVisible.value = true;
}

function customerName(customerId: string) {
  return poolCustomers.value.find((customer) => String(customer.id) === customerId)?.customerName ?? '未选择客户';
}

function validateClaimForm() {
  const errors: Partial<Record<'customerId' | 'reason', string>> = {};

  if (!claimForm.value.customerId) {
    errors.customerId = '请选择公海客户';
  }

  if (!claimForm.value.reason.trim()) {
    errors.reason = '请填写申请理由';
  }

  claimErrors.value = errors;
  return Object.keys(errors).length === 0;
}

function validateAssignForm() {
  const errors: Partial<Record<'customerId' | 'ownerName', string>> = {};

  if (!assignForm.value.customerId) {
    errors.customerId = '请选择待分配客户';
  }

  if (!assignForm.value.ownerName.trim()) {
    errors.ownerName = '请选择负责人';
  }

  assignErrors.value = errors;
  return Object.keys(errors).length === 0;
}

function submitClaimRequest() {
  if (!validateClaimForm()) return;

  poolActionPreview.value = {
    actionType: '领取申请',
    customerName: customerName(claimForm.value.customerId),
    operatorName: claimForm.value.applicantName.trim() || '未填写',
    reason: claimForm.value.reason.trim(),
    status: '本地待同步'
  };
}

function submitAssignRequest() {
  if (!validateAssignForm()) return;

  poolActionPreview.value = {
    actionType: '主管分配',
    customerName: customerName(assignForm.value.customerId),
    operatorName: assignForm.value.ownerName.trim(),
    reason: assignForm.value.reason.trim() || '未填写',
    status: '本地待同步'
  };
}

function resetClaimForm() {
  claimForm.value = emptyClaimForm();
  claimErrors.value = {};
}

function resetAssignForm() {
  assignForm.value = emptyAssignForm();
  assignErrors.value = {};
}

function cancelClaimRequest() {
  claimDialogVisible.value = false;
  resetClaimForm();
}

function cancelAssignRequest() {
  assignDialogVisible.value = false;
  resetAssignForm();
}
</script>

<template>
  <section class="module-view">
    <div class="module-header">
      <div>
        <p class="eyebrow">客户归属</p>
        <h2>客户公海池</h2>
        <p class="muted">用于承接离职客户、长期无人跟进客户和待分配客户，主管或老板统一分配。</p>
      </div>
      <div class="module-actions">
        <el-button data-test="open-assign-dialog" @click="openAssignDialog">批量分配</el-button>
        <el-button type="primary" data-test="open-claim-dialog" @click="openClaimDialog">领取申请</el-button>
      </div>
    </div>

    <div class="pool-rule-grid">
      <div>
        <span>待分配客户</span>
        <strong>{{ poolCustomers.length }}</strong>
      </div>
      <div>
        <span>待处理申请</span>
        <strong>{{ pendingPoolApprovals.length }}</strong>
      </div>
      <div>
        <span>领取限制</span>
        <strong>80/人</strong>
      </div>
      <div>
        <span>可见范围</span>
        <strong>全员可见</strong>
      </div>
    </div>

    <section class="content-band">
      <div class="section-title">
        <strong>公海客户列表</strong>
        <span>离职 / 退回 / 未分配</span>
      </div>
      <el-table :data="poolCustomers" border>
        <el-table-column prop="customerName" label="客户名称" min-width="190" />
        <el-table-column prop="customerType" label="类型" width="90" />
        <el-table-column prop="customerSource" label="来源" width="120" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusType(row)" effect="light">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="联系人" width="90">
          <template #default="{ row }">{{ contactCount(row) }}</template>
        </el-table-column>
        <el-table-column prop="lastFollowTime" label="最近跟进" width="160" />
        <el-table-column prop="remark" label="说明" min-width="260" />
      </el-table>
    </section>

    <section class="content-band">
      <div class="section-title">
        <strong>公海处理规则</strong>
        <span>一期建议</span>
      </div>
      <div class="rule-list">
        <div>
          <strong>销售领取</strong>
          <p>销售提交领取申请，主管或老板审批，通过后客户负责人变更为申请人。</p>
        </div>
        <div>
          <strong>主管分配</strong>
          <p>主管可直接把待分配客户分配给销售，系统保留原客户资料、联系人、活动和机会。</p>
        </div>
        <div>
          <strong>离职继承</strong>
          <p>销售离职后客户进入待分配状态，避免客户资料散落在个人微信和表格里。</p>
        </div>
      </div>
    </section>

    <section v-if="poolActionPreview" class="content-band pool-action-preview" data-test="pool-action-preview">
      <div class="section-title">
        <strong>本地处理预览</strong>
        <span>{{ poolActionPreview.status }}</span>
      </div>
      <dl>
        <div>
          <dt>处理类型</dt>
          <dd>{{ poolActionPreview.actionType }}</dd>
        </div>
        <div>
          <dt>客户</dt>
          <dd>{{ poolActionPreview.customerName }}</dd>
        </div>
        <div>
          <dt>申请/负责人</dt>
          <dd>{{ poolActionPreview.operatorName }}</dd>
        </div>
        <div>
          <dt>说明</dt>
          <dd>{{ poolActionPreview.reason }}</dd>
        </div>
      </dl>
      <p>当前仅生成前端本地处理预览，没有请求后端接口，也没有写入 mock 数据文件。</p>
    </section>

    <el-dialog v-model="claimDialogVisible" title="领取申请" width="680px" :teleported="false">
      <form v-if="claimDialogVisible" class="pool-form" data-test="claim-form" @submit.prevent="submitClaimRequest">
        <section class="form-section">
          <div class="form-section-heading">
            <strong>销售领取公海客户</strong>
            <span>销售提交申请，后续由主管或老板审批；当前仅做前端本地预览。</span>
          </div>

          <div class="form-grid">
            <label class="field">
              <span>公海客户 <em>*</em></span>
              <select v-model="claimForm.customerId" data-test="claim-customer">
                <option value="">请选择</option>
                <option v-for="customer in poolCustomers" :key="customer.id" :value="String(customer.id)">
                  {{ customer.customerName }} / {{ customer.status }}
                </option>
              </select>
              <small v-if="claimErrors.customerId" class="field-error">{{ claimErrors.customerId }}</small>
            </label>

            <label class="field">
              <span>申请人</span>
              <input v-model="claimForm.applicantName" data-test="claim-applicant" type="text" />
            </label>
          </div>

          <label class="field remark-field">
            <span>申请理由 <em>*</em></span>
            <textarea v-model="claimForm.reason" data-test="claim-reason" rows="3" />
            <small v-if="claimErrors.reason" class="field-error">{{ claimErrors.reason }}</small>
          </label>
        </section>

        <div class="form-actions">
          <el-button data-test="cancel-claim-request" @click="cancelClaimRequest">取消</el-button>
          <el-button data-test="reset-claim-request" @click="resetClaimForm">重置</el-button>
          <el-button type="primary" native-type="submit" data-test="submit-claim-request" @click="submitClaimRequest">
            生成领取预览
          </el-button>
        </div>
      </form>
    </el-dialog>

    <el-dialog v-model="assignDialogVisible" title="主管分配" width="680px" :teleported="false">
      <form v-if="assignDialogVisible" class="pool-form" data-test="assign-form" @submit.prevent="submitAssignRequest">
        <section class="form-section">
          <div class="form-section-heading">
            <strong>主管分配公海客户</strong>
            <span>主管或老板选择待分配客户和负责人；当前仅做前端本地预览。</span>
          </div>

          <div class="form-grid">
            <label class="field">
              <span>待分配客户 <em>*</em></span>
              <select v-model="assignForm.customerId" data-test="assign-customer">
                <option value="">请选择</option>
                <option v-for="customer in poolCustomers" :key="customer.id" :value="String(customer.id)">
                  {{ customer.customerName }} / {{ customer.status }}
                </option>
              </select>
              <small v-if="assignErrors.customerId" class="field-error">{{ assignErrors.customerId }}</small>
            </label>

            <label class="field">
              <span>分配给 <em>*</em></span>
              <select v-model="assignForm.ownerName" data-test="assign-owner">
                <option v-for="owner in ownerOptions" :key="owner" :value="owner">{{ owner }}</option>
              </select>
              <small v-if="assignErrors.ownerName" class="field-error">{{ assignErrors.ownerName }}</small>
            </label>
          </div>

          <label class="field remark-field">
            <span>分配说明</span>
            <textarea v-model="assignForm.reason" data-test="assign-reason" rows="3" />
          </label>
        </section>

        <div class="form-actions">
          <el-button data-test="cancel-assign-request" @click="cancelAssignRequest">取消</el-button>
          <el-button data-test="reset-assign-request" @click="resetAssignForm">重置</el-button>
          <el-button type="primary" native-type="submit" data-test="submit-assign-request" @click="submitAssignRequest">
            生成分配预览
          </el-button>
        </div>
      </form>
    </el-dialog>
  </section>
</template>

<style scoped>
.pool-form {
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

.form-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: flex-end;
}

.pool-action-preview {
  background: #f0fdf4;
  border-color: #bbf7d0;
}

.pool-action-preview dl {
  display: grid;
  gap: 12px;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  margin: 0;
}

.pool-action-preview dt {
  color: #64748b;
  font-size: 12px;
}

.pool-action-preview dd {
  color: #111827;
  font-size: 14px;
  font-weight: 700;
  margin: 4px 0 0;
  overflow-wrap: anywhere;
}

.pool-action-preview p {
  color: #475569;
  font-size: 13px;
  line-height: 1.6;
  margin: 12px 0 0;
}

@media (max-width: 720px) {
  .form-grid,
  .pool-action-preview dl {
    grid-template-columns: 1fr;
  }

  .form-actions {
    justify-content: flex-start;
  }
}
</style>
