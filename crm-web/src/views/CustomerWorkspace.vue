<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import type { CustomerWorkspaceData } from '../api/customerWorkspaceData';
import {
  loadCustomerWorkspaceDataBySource,
  type CustomerWorkspaceDataSource,
  type LoadCustomerWorkspaceDataBySourceOptions
} from '../api/customerWorkspaceDataSource';
import {
  buildCustomerNodeSignals,
  flattenCustomerTree,
  getCustomerNodeKind,
  type CustomerNodeKind
} from '../domain/customerGraph';
import { activityRecords, approvals, contacts, customers, opportunities, tasks } from '../domain/demoData';
import type { ActivityRecord, Contact, Customer, CustomerTreeNode } from '../domain/types';

const props = withDefaults(
  defineProps<{
    dataSource?: CustomerWorkspaceDataSource;
    workspaceLoader?: (
      customerId: number,
      options?: LoadCustomerWorkspaceDataBySourceOptions
    ) => Promise<CustomerWorkspaceData>;
  }>(),
  {
    dataSource: undefined,
    workspaceLoader: loadCustomerWorkspaceDataBySource
  }
);

const selectedCustomerId = ref(3);
const isLoading = ref(true);
const loadError = ref('');
const workspaceData = ref<CustomerWorkspaceData | null>(null);

const customerTree = computed(() => workspaceData.value?.customerTree ?? []);
const selectedCustomer = computed(() => workspaceData.value?.customer ?? null);
const selectedContacts = computed(() => workspaceData.value?.contacts ?? []);
const selectedActivities = computed(() => workspaceData.value?.activities ?? []);
const selectedOpportunities = computed(() => workspaceData.value?.opportunities ?? []);
const selectedTasks = computed(() => workspaceData.value?.tasks ?? []);
const selectedApprovals = computed(() => workspaceData.value?.approvals ?? []);
const showIntegrationFields = computed(
  () => props.dataSource === 'api' || import.meta.env.VITE_CRM_USE_REAL_API === 'true'
);
const customerNodeSignals = computed(() =>
  buildCustomerNodeSignals({
    customers: [...customers, ...flattenCustomerTree(customerTree.value)],
    contacts: [...contacts, ...selectedContacts.value],
    activities: [...activityRecords, ...selectedActivities.value],
    opportunities: [...opportunities, ...selectedOpportunities.value],
    tasks: [...tasks, ...selectedTasks.value],
    approvals: [...approvals, ...selectedApprovals.value]
  })
);
const selectedContactRows = computed(() =>
  selectedContacts.value.map((contact) => ({
    ...contact,
    latestActivityTime: latestContactActivityTime(contact, selectedActivities.value)
  }))
);

onMounted(() => {
  void loadWorkspaceData(selectedCustomerId.value);
});

function selectNode(node: CustomerTreeNode) {
  void loadWorkspaceData(node.id);
}

async function loadWorkspaceData(customerId: number) {
  selectedCustomerId.value = customerId;
  isLoading.value = true;
  loadError.value = '';

  try {
    workspaceData.value = await props.workspaceLoader(customerId, { source: props.dataSource });
  } catch (error) {
    loadError.value = error instanceof Error ? error.message : '客户工作台数据加载异常';
  } finally {
    isLoading.value = false;
  }
}

function statusType(status?: Customer['status']) {
  if (status === '正常') return 'success';
  if (status === '公海') return 'warning';
  if (status === '待分配' || status === '待接收') return 'info';
  if (status === '废弃') return 'danger';
  return '';
}

function nodeKind(node: CustomerTreeNode): CustomerNodeKind {
  return getCustomerNodeKind(node, customerNodeSignals.value);
}

function nodeKindLabel(node: CustomerTreeNode) {
  return nodeKind(node) === 'realCustomer' ? '真实客户' : '组织节点';
}

function nodeKindTagType(node: CustomerTreeNode) {
  return nodeKind(node) === 'realCustomer' ? 'success' : 'info';
}

function latestContactActivityTime(contact: Contact, currentActivities: ActivityRecord[]) {
  const latestActivity = currentActivities
    .filter((activity) => activity.customerId === contact.customerId && activity.contactIds.includes(contact.id))
    .sort((left, right) => right.activityTime.localeCompare(left.activityTime))[0];

  return latestActivity?.activityTime ?? '暂无';
}
</script>

<template>
  <section class="workspace">
    <el-alert
      v-if="loadError"
      class="workspace-alert"
      title="客户工作台加载失败"
      :description="loadError"
      type="error"
      show-icon
      :closable="false"
    />

    <el-skeleton v-if="isLoading" class="workspace-loading" :rows="8" animated />

    <el-empty v-else-if="!selectedCustomer" class="workspace-empty" description="暂无客户数据" />

    <template v-else>
    <aside class="tree-panel">
      <div class="panel-title">
        <strong>客户层级</strong>
        <span>集团 / 水司 / 水厂</span>
      </div>
      <el-tree
        :data="customerTree"
        node-key="id"
        default-expand-all
        highlight-current
        :current-node-key="selectedCustomerId"
        :props="{ label: 'customerName', children: 'children' }"
        @node-click="selectNode"
      >
        <template #default="{ data }">
          <span class="tree-node" :class="`node-${nodeKind(data)}`">
            <span class="tree-node-name">{{ data.customerName }}</span>
            <span class="tree-node-tags">
              <el-tag size="small" effect="plain">{{ data.customerType }}</el-tag>
              <el-tag size="small" :type="nodeKindTagType(data)" effect="light">{{ nodeKindLabel(data) }}</el-tag>
            </span>
          </span>
        </template>
      </el-tree>
    </aside>

    <section class="detail-panel">
      <div class="customer-heading">
        <div>
          <div class="title-row">
            <h2>{{ selectedCustomer.customerName }}</h2>
            <el-tag :type="statusType(selectedCustomer.status)" effect="light">{{ selectedCustomer.status }}</el-tag>
          </div>
          <p class="muted">
            来源：{{ selectedCustomer.customerSource }} · 负责人：{{ selectedCustomer.ownerName || '待分配' }}
          </p>
        </div>
        <el-button>申请转移/领取</el-button>
      </div>

        <el-tabs>
        <el-tab-pane label="资料">
          <div class="info-grid">
            <div><span>客户类型</span><strong>{{ selectedCustomer.customerType }}</strong></div>
            <div><span>行业</span><strong>{{ selectedCustomer.industry || '未填写' }}</strong></div>
            <div><span>电话</span><strong>{{ selectedCustomer.phone || '未填写' }}</strong></div>
            <div><span>客户级别</span><strong>{{ selectedCustomer.customerLevel || '未填写' }}</strong></div>
            <div v-if="showIntegrationFields"><span>公司微信</span><strong>{{ selectedCustomer.companyWechat || '未填写' }}</strong></div>
            <div v-if="showIntegrationFields"><span>企业微信</span><strong>{{ selectedCustomer.enterpriseWechat || '未填写' }}</strong></div>
            <div v-if="showIntegrationFields"><span>客户群</span><strong>{{ selectedCustomer.customerGroupWechat || '未填写' }}</strong></div>
            <div v-if="showIntegrationFields"><span>公众号</span><strong>{{ selectedCustomer.officialAccount || '未填写' }}</strong></div>
            <div><span>省市区</span><strong>{{ selectedCustomer.province || '' }} {{ selectedCustomer.city || '' }} {{ selectedCustomer.district || '' }}</strong></div>
            <div><span>详细地址</span><strong>{{ selectedCustomer.address || '未填写' }}</strong></div>
          </div>
        </el-tab-pane>

        <el-tab-pane :label="`联系人 (${selectedContacts.length})`">
          <p class="tab-note">当前客户联系人。全局联系人请从一级“联系人”模块查看。</p>
          <el-table :data="selectedContactRows" border>
            <el-table-column prop="name" label="姓名" width="120" />
            <el-table-column prop="contactRole" label="联系人角色" width="150" />
            <el-table-column prop="departmentName" label="部门" width="120" />
            <el-table-column prop="position" label="职务" width="120" />
            <el-table-column prop="mobile" label="手机号" width="160" />
            <el-table-column v-if="showIntegrationFields" prop="wechat" label="微信" width="150" />
            <el-table-column v-if="showIntegrationFields" prop="influenceLevel" label="影响力" width="120" />
            <el-table-column label="主要联系人" width="110">
              <template #default="{ row }">
                <el-tag v-if="row.isPrimary" type="success">是</el-tag>
                <span v-else class="muted">否</span>
              </template>
            </el-table-column>
            <el-table-column prop="latestActivityTime" label="最近跟进/活动" width="170" />
          </el-table>
        </el-tab-pane>

        <el-tab-pane :label="`活动记录 (${selectedActivities.length})`">
          <el-timeline>
            <el-timeline-item
              v-for="record in selectedActivities"
              :key="record.id"
              :timestamp="record.activityTime"
              placement="top"
            >
              <div class="timeline-card">
                <div class="timeline-title">
                  <strong>{{ record.title }}</strong>
                  <el-tag size="small">{{ record.activityType }}</el-tag>
                </div>
                <p>{{ record.content }}</p>
                <p class="muted">客户反馈：{{ record.customerFeedback || '未填写' }}</p>
              </div>
            </el-timeline-item>
          </el-timeline>
        </el-tab-pane>

        <el-tab-pane :label="`销售机会 (${selectedOpportunities.length})`">
          <el-table :data="selectedOpportunities" border>
            <el-table-column prop="opportunityName" label="机会名称" min-width="240" />
            <el-table-column prop="stage" label="阶段" width="140" />
            <el-table-column prop="status" label="状态" width="100" />
            <el-table-column prop="amount" label="预计金额" width="130" />
            <el-table-column prop="expectedCloseDate" label="预计结单" width="130" />
            <el-table-column prop="ownerName" label="负责人" width="110" />
            <el-table-column label="下一步动作" min-width="220">
              <template #default="{ row }">
                {{ row.nextAction || '未填写' }}
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane :label="`任务 (${selectedTasks.length})`">
          <el-table :data="selectedTasks" border>
            <el-table-column prop="taskTitle" label="任务标题" min-width="220" />
            <el-table-column prop="taskType" label="类型" width="110" />
            <el-table-column label="优先级" width="100">
              <template #default="{ row }">
                {{ row.priority || '普通' }}
              </template>
            </el-table-column>
            <el-table-column prop="assignerName" label="指派人" width="110" />
            <el-table-column prop="executorName" label="执行人" width="110" />
            <el-table-column prop="dueTime" label="截止时间" width="170" />
            <el-table-column prop="status" label="状态" width="100" />
            <el-table-column label="下一步动作" min-width="220">
              <template #default="{ row }">
                {{ row.nextAction || '未填写' }}
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane :label="`审批 (${selectedApprovals.length})`">
          <el-empty v-if="selectedApprovals.length === 0" description="当前客户暂无审批" />
          <el-table v-else :data="selectedApprovals" border>
            <el-table-column prop="approvalType" label="审批类型" width="140" />
            <el-table-column prop="applicantName" label="申请人" width="110" />
            <el-table-column prop="approverName" label="审批人" width="110" />
            <el-table-column prop="status" label="状态" width="100" />
            <el-table-column label="申请时间" width="170">
              <template #default="{ row }">
                {{ row.applyTime || '未填写' }}
              </template>
            </el-table-column>
            <el-table-column prop="applyReason" label="申请原因" min-width="240" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </section>
    </template>
  </section>
</template>

<style scoped>
.workspace {
  display: grid;
  grid-template-columns: 330px minmax(0, 1fr);
  gap: 18px;
}

.workspace-alert,
.workspace-empty,
.workspace-loading {
  grid-column: 1 / -1;
}

.tree-panel,
.detail-panel {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  min-height: 620px;
  min-width: 0;
}

.tree-panel {
  padding: 18px;
}

.panel-title {
  border-bottom: 1px solid #eef2f7;
  margin-bottom: 14px;
  padding-bottom: 12px;
}

.panel-title strong,
.panel-title span {
  display: block;
}

.panel-title span {
  color: #64748b;
  font-size: 13px;
  margin-top: 3px;
}

.tree-node {
  align-items: flex-start;
  display: grid;
  gap: 8px;
  min-width: 0;
}

.tree-node-name {
  color: #111827;
  font-weight: 600;
  line-height: 1.4;
  overflow-wrap: anywhere;
}

.tree-node.node-organization .tree-node-name {
  color: #475569;
  font-weight: 500;
}

.tree-node-tags {
  align-items: center;
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.tab-note {
  background: #f8fafc;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  color: #475569;
  font-size: 13px;
  line-height: 1.6;
  margin: 0 0 12px;
  padding: 10px 12px;
}

.detail-panel {
  padding: 20px 22px;
}

.customer-heading {
  align-items: flex-start;
  border-bottom: 1px solid #eef2f7;
  display: flex;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 14px;
  padding-bottom: 16px;
}

.title-row {
  align-items: center;
  display: flex;
  gap: 10px;
}

h2 {
  font-size: 24px;
  line-height: 1.2;
  margin: 0;
}

.customer-heading p {
  margin: 8px 0 0;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0;
  border: 1px solid #e5e7eb;
  border-bottom: 0;
  border-right: 0;
}

.info-grid div {
  border-bottom: 1px solid #e5e7eb;
  border-right: 1px solid #e5e7eb;
  min-height: 78px;
  padding: 13px 15px;
}

.info-grid span,
.info-grid strong {
  display: block;
}

.info-grid span {
  color: #64748b;
  font-size: 13px;
}

.info-grid strong {
  font-size: 16px;
  font-weight: 600;
  margin-top: 7px;
  overflow-wrap: anywhere;
}

.timeline-card {
  background: #f8fafc;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 12px 14px;
}

.timeline-title {
  align-items: center;
  display: flex;
  gap: 8px;
}

.timeline-card p {
  line-height: 1.65;
  margin: 8px 0 0;
}

@media (max-width: 1180px) {
  .workspace {
    grid-template-columns: 1fr;
  }

  .tree-panel,
  .detail-panel {
    min-height: auto;
  }
}

@media (max-width: 720px) {
  .customer-heading {
    display: grid;
  }

  .title-row {
    align-items: flex-start;
    flex-direction: column;
  }

  h2 {
    font-size: 21px;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
