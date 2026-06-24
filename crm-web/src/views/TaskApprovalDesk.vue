<script setup lang="ts">
import { computed } from 'vue';
import { activityRecords, approvals, contacts, customers, opportunities, tasks } from '../domain/demoData';
import { getApprovalSummary, getSalespersonHoldings } from '../domain/crmMetrics';
import { buildCustomerNodeSignals } from '../domain/customerGraph';
import type { ApprovalRequest, TaskItem } from '../domain/types';

const approvalSummary = computed(() => getApprovalSummary(approvals));
const customerNodeSignals = buildCustomerNodeSignals({
  customers,
  contacts,
  activities: activityRecords,
  opportunities,
  tasks,
  approvals
});
const holdings = computed(() => getSalespersonHoldings(customers, customerNodeSignals));
const holdingLimit = 80;

function customerName(customerId: number) {
  return customers.find((customer) => customer.id === customerId)?.customerName ?? '未知客户';
}

function taskType(task: TaskItem) {
  if (task.status === '逾期') return 'danger';
  if (task.status === '已完成') return 'success';
  if (task.priority === '紧急') return 'warning';
  return 'info';
}

function approvalType(approval: ApprovalRequest) {
  if (approval.status === '待审批') return 'warning';
  if (approval.status === '已通过') return 'success';
  if (approval.status === '已驳回') return 'danger';
  return 'info';
}
</script>

<template>
  <section class="module-view">
    <div class="module-header">
      <div>
        <p class="eyebrow">主管工作台</p>
        <h2>任务与审批</h2>
        <p class="muted">任务用于指派销售动作，审批只处理客户归属、领取、转移、废弃和合并等关键动作。</p>
      </div>
      <div class="module-actions">
        <el-button>指派任务</el-button>
        <el-button type="primary">处理审批</el-button>
      </div>
    </div>

    <div class="approval-summary">
      <div>
        <span>待审批</span>
        <strong>{{ approvalSummary.pending }}</strong>
      </div>
      <div>
        <span>已通过</span>
        <strong>{{ approvalSummary.approved }}</strong>
      </div>
      <div>
        <span>已驳回</span>
        <strong>{{ approvalSummary.rejected }}</strong>
      </div>
      <div>
        <span>客户持有上限</span>
        <strong>{{ holdingLimit }}</strong>
      </div>
    </div>

    <section class="two-column-layout">
      <div class="content-band">
        <div class="section-title">
          <strong>任务列表</strong>
          <span>{{ tasks.length }} 条</span>
        </div>
        <div class="task-list">
          <article v-for="task in tasks" :key="task.id" class="task-row">
            <div>
              <div class="title-line">
                <strong>{{ task.taskTitle }}</strong>
                <el-tag :type="taskType(task)" effect="light">{{ task.status }}</el-tag>
              </div>
              <p class="muted">{{ customerName(task.customerId) }} · {{ task.taskType }} · {{ task.taskContent }}</p>
              <p v-if="task.nextAction" class="muted">下一步：{{ task.nextAction }}</p>
            </div>
            <div class="task-meta">
              <span>指派：{{ task.assignerName }}</span>
              <span>执行：{{ task.executorName }}</span>
              <span>截止：{{ task.dueTime || '未填写' }}</span>
            </div>
          </article>
        </div>
      </div>

      <aside class="side-panel">
        <div class="section-title">
          <strong>销售持有量</strong>
          <span>每人上限 {{ holdingLimit }}</span>
        </div>
        <div class="holding-list">
          <div v-for="item in holdings" :key="item.ownerName" class="holding-item">
            <span>{{ item.ownerName }}</span>
            <el-progress :percentage="Math.round((item.customerCount / holdingLimit) * 100)" :show-text="false" />
            <strong>{{ item.customerCount }}</strong>
          </div>
        </div>
      </aside>
    </section>

    <section class="content-band">
      <div class="section-title">
        <strong>审批申请</strong>
        <span>{{ approvals.length }} 条</span>
      </div>
      <el-table :data="approvals" border>
        <el-table-column prop="approvalType" label="审批类型" width="150" />
        <el-table-column label="客户" min-width="170">
          <template #default="{ row }">{{ customerName(row.customerId) }}</template>
        </el-table-column>
        <el-table-column prop="applicantName" label="申请人" width="110" />
        <el-table-column prop="approverName" label="审批人" width="110" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="approvalType(row)" effect="light">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyReason" label="申请原因" min-width="260" />
      </el-table>
    </section>
  </section>
</template>
