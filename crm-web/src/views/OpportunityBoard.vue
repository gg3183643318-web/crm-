<script setup lang="ts">
import { computed, ref } from 'vue';
import { customers, opportunities } from '../domain/demoData';
import { getOpportunityStageSummary, opportunityStages } from '../domain/crmMetrics';
import type { Opportunity, OpportunityStage } from '../domain/types';

const selectedStage = ref<OpportunityStage | '全部'>('全部');
const advanceDialogVisible = ref(false);
const selectedOpportunity = ref<Opportunity | null>(null);
const advanceForm = ref({
  nextStage: '' as OpportunityStage | '',
  nextAction: '',
  remark: ''
});
const advanceErrors = ref<Partial<Record<'nextStage' | 'nextAction', string>>>({});
const advancePreview = ref<{
  opportunityName: string;
  fromStage: OpportunityStage;
  toStage: OpportunityStage;
  nextAction: string;
  remark: string;
} | null>(null);

const stageSummary = computed(() => getOpportunityStageSummary(opportunities));
const filteredOpportunities = computed(() =>
  selectedStage.value === '全部'
    ? opportunities
    : opportunities.filter((opportunity) => opportunity.stage === selectedStage.value)
);
const availableNextStages = computed(() => {
  if (!selectedOpportunity.value) return opportunityStages;

  const currentIndex = opportunityStages.indexOf(selectedOpportunity.value.stage);
  return currentIndex >= 0 ? opportunityStages.slice(currentIndex + 1) : opportunityStages;
});

function customerName(opportunity: Opportunity) {
  return customers.find((customer) => customer.id === opportunity.customerId)?.customerName ?? '未知客户';
}

function formatAmount(amount?: number) {
  if (!amount) return '未填写';
  return `${Math.round(amount / 10000)}万`;
}

function stageTone(stage: OpportunityStage) {
  if (stage === '赢单') return 'success';
  if (stage === '谈判审核') return 'warning';
  if (stage === '方案/报价') return 'primary';
  return 'info';
}

function defaultNextStage(opportunity: Opportunity) {
  const currentIndex = opportunityStages.indexOf(opportunity.stage);
  return opportunityStages[currentIndex + 1] ?? '';
}

function openAdvanceDialog(opportunity: Opportunity) {
  selectedOpportunity.value = opportunity;
  advanceForm.value = {
    nextStage: defaultNextStage(opportunity),
    nextAction: opportunity.nextAction ?? '',
    remark: ''
  };
  advanceErrors.value = {};
  advancePreview.value = null;
  advanceDialogVisible.value = true;
}

function validateAdvanceForm() {
  const errors: Partial<Record<'nextStage' | 'nextAction', string>> = {};

  if (!advanceForm.value.nextStage) {
    errors.nextStage = '请选择推进阶段';
  }

  if (!advanceForm.value.nextAction.trim()) {
    errors.nextAction = '请填写下一步动作';
  }

  advanceErrors.value = errors;
  return Object.keys(errors).length === 0;
}

function submitAdvanceForm() {
  if (!selectedOpportunity.value || !validateAdvanceForm()) return;

  advancePreview.value = {
    opportunityName: selectedOpportunity.value.opportunityName,
    fromStage: selectedOpportunity.value.stage,
    toStage: advanceForm.value.nextStage as OpportunityStage,
    nextAction: advanceForm.value.nextAction.trim(),
    remark: advanceForm.value.remark.trim() || '未填写'
  };
}

function resetAdvanceForm() {
  if (!selectedOpportunity.value) return;

  advanceForm.value = {
    nextStage: defaultNextStage(selectedOpportunity.value),
    nextAction: selectedOpportunity.value.nextAction ?? '',
    remark: ''
  };
  advanceErrors.value = {};
  advancePreview.value = null;
}

function closeAdvanceDialog() {
  advanceDialogVisible.value = false;
  selectedOpportunity.value = null;
  advanceErrors.value = {};
}
</script>

<template>
  <section class="module-view">
    <div class="module-header">
      <div>
        <p class="eyebrow">项目推进</p>
        <h2>销售机会看板</h2>
        <p class="muted">固定五个阶段：初步接洽、需求确定、方案/报价、谈判审核、赢单。</p>
      </div>
      <div class="module-actions">
        <el-segmented v-model="selectedStage" :options="['全部', ...opportunityStages]" />
        <el-button type="primary">新建机会</el-button>
      </div>
    </div>

    <div class="stage-grid">
      <button
        v-for="item in stageSummary"
        :key="item.stage"
        class="stage-card"
        :class="{ active: selectedStage === item.stage }"
        type="button"
        @click="selectedStage = item.stage"
      >
        <span>{{ item.stage }}</span>
        <strong>{{ item.count }}</strong>
        <em>{{ formatAmount(item.amount) }}</em>
      </button>
    </div>

    <section class="content-band">
      <div class="section-title">
        <strong>机会列表</strong>
        <span>{{ filteredOpportunities.length }} 条</span>
      </div>
      <div class="opportunity-list">
        <article v-for="opportunity in filteredOpportunities" :key="opportunity.id" class="opportunity-row">
          <div class="opportunity-main">
            <div class="title-line">
              <strong>{{ opportunity.opportunityName }}</strong>
              <el-tag :type="stageTone(opportunity.stage)" effect="light">{{ opportunity.stage }}</el-tag>
            </div>
            <p class="muted">{{ customerName(opportunity) }} · {{ opportunity.opportunitySource || '来源未填写' }}</p>
            <p>{{ opportunity.nextAction || '暂无下一步动作' }}</p>
          </div>
          <div class="opportunity-meta">
            <span>负责人：{{ opportunity.ownerName }}</span>
            <span>预计金额：{{ formatAmount(opportunity.amount) }}</span>
            <span>赢率：{{ opportunity.winRate }}%</span>
            <span>预计结单：{{ opportunity.expectedCloseDate || '未填写' }}</span>
          </div>
          <div class="opportunity-actions">
            <el-button
              v-if="opportunity.stage !== '赢单'"
              type="primary"
              plain
              :data-test="`advance-opportunity-${opportunity.id}`"
              @click="openAdvanceDialog(opportunity)"
            >
              推进阶段
            </el-button>
            <el-tag v-else type="success" effect="light">已赢单</el-tag>
          </div>
        </article>
      </div>
    </section>

    <el-dialog v-model="advanceDialogVisible" title="推进销售机会" width="720px" :teleported="false">
      <form v-if="selectedOpportunity" class="opportunity-advance-form" @submit.prevent="submitAdvanceForm">
        <section class="advance-section">
          <div class="advance-heading">
            <strong>{{ selectedOpportunity.opportunityName }}</strong>
            <span>当前阶段：{{ selectedOpportunity.stage }}</span>
          </div>
          <p class="muted">当前仅生成前端本地待保存预览，没有请求后端接口。</p>

          <div class="advance-grid">
            <label class="field">
              <span>推进到阶段 <em>*</em></span>
              <select v-model="advanceForm.nextStage" data-test="opportunity-advance-stage">
                <option value="">请选择</option>
                <option v-for="stage in availableNextStages" :key="stage" :value="stage">
                  {{ stage }}
                </option>
              </select>
              <small v-if="advanceErrors.nextStage" class="field-error">{{ advanceErrors.nextStage }}</small>
            </label>

            <label class="field">
              <span>下一步动作 <em>*</em></span>
              <input
                v-model="advanceForm.nextAction"
                data-test="opportunity-advance-next-action"
                type="text"
                placeholder="例如：约客户确认设备参数和采购预算"
              />
              <small v-if="advanceErrors.nextAction" class="field-error">{{ advanceErrors.nextAction }}</small>
            </label>

            <label class="field wide">
              <span>推进备注</span>
              <textarea
                v-model="advanceForm.remark"
                data-test="opportunity-advance-remark"
                rows="3"
                placeholder="记录本次推进依据、客户反馈或内部审批说明"
              />
            </label>
          </div>
        </section>

        <section v-if="advancePreview" class="advance-preview" data-test="opportunity-advance-preview">
          <div>
            <strong>本地待保存预览</strong>
            <span>没有请求后端接口，后续等待机会阶段写接口稳定后再接入。</span>
          </div>
          <dl>
            <div>
              <dt>机会</dt>
              <dd>{{ advancePreview.opportunityName }}</dd>
            </div>
            <div>
              <dt>阶段变化</dt>
              <dd>{{ advancePreview.fromStage }} → {{ advancePreview.toStage }}</dd>
            </div>
            <div>
              <dt>下一步动作</dt>
              <dd>{{ advancePreview.nextAction }}</dd>
            </div>
            <div>
              <dt>备注</dt>
              <dd>{{ advancePreview.remark }}</dd>
            </div>
          </dl>
        </section>

        <div class="advance-actions">
          <el-button data-test="cancel-opportunity-advance" @click="closeAdvanceDialog">取消</el-button>
          <el-button data-test="reset-opportunity-advance" @click="resetAdvanceForm">重置</el-button>
          <el-button
            type="primary"
            native-type="submit"
            data-test="submit-opportunity-advance"
            @click="submitAdvanceForm"
          >
            生成本地预览
          </el-button>
        </div>
      </form>
    </el-dialog>
  </section>
</template>

<style scoped>
.opportunity-row {
  align-items: flex-start;
  display: grid;
  grid-template-columns: minmax(0, 1.4fr) minmax(220px, 0.8fr) auto;
  gap: 16px;
}

.opportunity-actions {
  align-items: center;
  display: flex;
  min-width: 96px;
}

.opportunity-advance-form {
  display: grid;
  gap: 16px;
}

.advance-section {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 14px;
}

.advance-heading strong,
.advance-heading span {
  display: block;
}

.advance-heading span {
  color: #64748b;
  font-size: 13px;
  margin-top: 4px;
}

.advance-grid {
  display: grid;
  gap: 14px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  margin-top: 14px;
}

.field {
  display: grid;
  gap: 7px;
}

.field span {
  color: #334155;
  font-size: 13px;
  font-weight: 600;
}

.field em {
  color: #dc2626;
  font-style: normal;
}

.field input,
.field select,
.field textarea {
  border: 1px solid #cbd5e1;
  border-radius: 8px;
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

.field.wide {
  grid-column: 1 / -1;
}

.field-error {
  color: #dc2626;
  font-size: 12px;
}

.advance-preview {
  background: #f8fafc;
  border: 1px solid #dbeafe;
  border-radius: 8px;
  padding: 14px;
}

.advance-preview > div:first-child {
  display: grid;
  gap: 4px;
}

.advance-preview span {
  color: #64748b;
  font-size: 13px;
}

.advance-preview dl {
  display: grid;
  gap: 10px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  margin: 12px 0 0;
}

.advance-preview dt {
  color: #64748b;
  font-size: 12px;
}

.advance-preview dd {
  color: #111827;
  font-weight: 600;
  margin: 4px 0 0;
  overflow-wrap: anywhere;
}

.advance-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: flex-end;
}

@media (max-width: 900px) {
  .opportunity-row {
    grid-template-columns: 1fr;
  }

  .advance-grid,
  .advance-preview dl {
    grid-template-columns: 1fr;
  }
}
</style>
