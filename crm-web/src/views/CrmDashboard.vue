<script setup lang="ts">
import { computed, ref } from 'vue';
import {
  Aim,
  Bell,
  Briefcase,
  ChatLineRound,
  Connection,
  DocumentChecked,
  FolderOpened,
  OfficeBuilding,
  Plus,
  Upload,
  TrendCharts
} from '@element-plus/icons-vue';
import ActivityCenter from './ActivityCenter.vue';
import ContactCenter from './ContactCenter.vue';
import CustomerWorkspace from './CustomerWorkspace.vue';
import OpportunityBoard from './OpportunityBoard.vue';
import PublicPool from './PublicPool.vue';
import TaskApprovalDesk from './TaskApprovalDesk.vue';
import { customersApi, type CustomerDuplicateCheckRequest, type CustomerDuplicateCheckResponse } from '../api/customersApi';
import { getPublicPoolCustomers } from '../domain/crmMetrics';
import { buildCustomerNodeSignals, getRealCustomers } from '../domain/customerGraph';
import { activityRecords, approvals, contacts, customers, opportunities, tasks } from '../domain/demoData';

type ModuleKey = 'customers' | 'contacts' | 'opportunities' | 'activities' | 'approvals' | 'publicPool';
type DuplicateCheckSource = 'mock' | 'api';

interface CustomerCreateForm {
  customerName: string;
  customerShortName: string;
  customerType: string;
  parentCustomerName: string;
  mobile: string;
  unifiedSocialCreditCode: string;
  ownerName: string;
  customerSource: string;
  status: string;
  companyWechat: string;
  enterpriseWechat: string;
  customerGroupWechat: string;
  officialAccount: string;
  industry: string;
  address: string;
  remark: string;
}

interface CustomerCreatePreview extends CustomerCreateForm {
  duplicateActionLabel: string;
}

type DuplicateSeverity = 'none' | 'weak' | 'strong' | 'error';
type DuplicateMatchSeverity = Exclude<DuplicateSeverity, 'none' | 'error'>;
type DuplicateAction = 'continue' | 'update' | 'skip';

interface DuplicateMatch {
  customerId: number;
  customerName: string;
  matchReasons: string[];
  ownerName?: string;
  status?: string;
  severity: DuplicateMatchSeverity;
}

interface DuplicateCheckResult {
  severity: DuplicateSeverity;
  message: string;
  matches: DuplicateMatch[];
  suggestedAction: DuplicateAction;
  selectedAction: DuplicateAction;
}

type DuplicateCheckApi = (request: CustomerDuplicateCheckRequest) => Promise<CustomerDuplicateCheckResponse>;

type ImportAction = 'create' | 'update' | 'skip';
type ImportValidationStatus = '正常' | '重复' | '错误';

interface ImportPreviewRow {
  id: number;
  customerName: string;
  customerType: string;
  parentCustomerName: string;
  ownerName: string;
  contactName: string;
  mobile: string;
  wechat: string;
  unifiedSocialCreditCode: string;
  customerSource: string;
  validationStatus: ImportValidationStatus;
  validationMessage: string;
  action: ImportAction;
}

const activeModule = ref<ModuleKey>('customers');
const props = withDefaults(
  defineProps<{
    duplicateCheckSource?: DuplicateCheckSource;
    duplicateCheckApi?: DuplicateCheckApi;
  }>(),
  {
    duplicateCheckSource: undefined,
    duplicateCheckApi: undefined
  }
);
const createDialogVisible = ref(false);
const importDialogVisible = ref(false);

const emptyCreateCustomerForm = (): CustomerCreateForm => ({
  customerName: '',
  customerShortName: '',
  customerType: '',
  parentCustomerName: '',
  mobile: '',
  unifiedSocialCreditCode: '',
  ownerName: '',
  customerSource: '销售自拓',
  status: '正常',
  companyWechat: '',
  enterpriseWechat: '',
  customerGroupWechat: '',
  officialAccount: '',
  industry: '',
  address: '',
  remark: ''
});

const createCustomerForm = ref<CustomerCreateForm>(emptyCreateCustomerForm());
const createCustomerErrors = ref<Partial<Record<'customerName' | 'customerType', string>>>({});
const pendingCustomerPreview = ref<CustomerCreatePreview | null>(null);
const duplicateCheckResult = ref<DuplicateCheckResult | null>(null);
const importPreviewRows = ref<ImportPreviewRow[]>([]);
const selectedImportFileName = ref('');

const customerTypeOptions = ['集团', '水司', '水厂', '公司'] as const;
const customerSourceOptions = ['Excel导入', '销售自拓', '外部咨询', '公司分配', '公海领取', '离职继承', '其他'];
const customerStatusOptions = ['正常', '待分配', '待接收', '公海'];
const parentCustomerOptions = computed(() => customers.map((customer) => customer.customerName));
const importActionOptions: Array<{ value: ImportAction; label: string }> = [
  { value: 'create', label: '创建' },
  { value: 'update', label: '更新' },
  { value: 'skip', label: '跳过' }
];
const duplicateActionOptions: Array<{ value: DuplicateAction; label: string }> = [
  { value: 'continue', label: '继续创建' },
  { value: 'update', label: '更新已有客户' },
  { value: 'skip', label: '跳过' }
];

const resolvedDuplicateCheckSource = computed<DuplicateCheckSource>(() => {
  if (props.duplicateCheckSource) return props.duplicateCheckSource;
  return import.meta.env.VITE_CRM_USE_REAL_API === 'true' ? 'api' : 'mock';
});

const duplicateCheckModeLabel = computed(() =>
  resolvedDuplicateCheckSource.value === 'api' ? '真实接口查重' : '本地查重'
);

const duplicateCheckModeDescription = computed(() =>
  resolvedDuplicateCheckSource.value === 'api'
    ? '调用后端只读查重接口，不创建客户、不写入数据库。'
    : '使用前端 mock 数据做交互演示，不请求后端查重接口。'
);

const modules = [
  { key: 'customers', label: '客户工作台', icon: OfficeBuilding, testId: 'nav-customers' },
  { key: 'contacts', label: '联系人', icon: Connection, testId: 'nav-contacts' },
  { key: 'opportunities', label: '销售机会', icon: TrendCharts, testId: 'nav-opportunities' },
  { key: 'activities', label: '活动记录', icon: ChatLineRound, testId: 'nav-activities' },
  { key: 'approvals', label: '任务审批', icon: DocumentChecked, testId: 'nav-approvals' },
  { key: 'publicPool', label: '公海池', icon: FolderOpened, testId: 'nav-public-pool' }
] as const;

const activeModuleInfo = computed(() => modules.find((module) => module.key === activeModule.value) ?? modules[0]);
const activeSubtitle = computed(() => {
  if (activeModule.value === 'customers') return '围绕客户、联系人、跟进记录和项目机会沉淀销售资产。';
  if (activeModule.value === 'contacts') return '全局查看联系人、所属客户、影响力和最近跟进，方便销售从人反查客户。';
  if (activeModule.value === 'opportunities') return '按固定五阶段管理项目推进，区分赢单和输单状态。';
  if (activeModule.value === 'activities') return '记录销售拜访、电话、微信、会议和来电过程。';
  if (activeModule.value === 'approvals') return '处理任务指派、客户领取、转移、继承和公海审批。';
  return '统一承接公海、待分配和离职继承客户。';
});

const customerNodeSignals = buildCustomerNodeSignals({
  customers,
  contacts,
  activities: activityRecords,
  opportunities,
  tasks,
  approvals
});
const realCustomerCount = getRealCustomers(customers, customerNodeSignals).length;

const stats = [
  { label: '客户', value: realCustomerCount, icon: OfficeBuilding, tone: 'blue' },
  { label: '联系人', value: contacts.length, icon: Connection, tone: 'green' },
  { label: '活动记录', value: activityRecords.length, icon: DocumentChecked, tone: 'orange' },
  { label: '销售机会', value: opportunities.length, icon: TrendCharts, tone: 'purple' },
  { label: '待办任务', value: tasks.filter((task) => task.status !== '已完成').length, icon: Aim, tone: 'cyan' },
  { label: '待审批', value: approvals.filter((approval) => approval.status === '待审批').length, icon: Bell, tone: 'red' },
  { label: '公海客户', value: getPublicPoolCustomers(customers, customerNodeSignals).length, icon: Briefcase, tone: 'slate' }
];

const importSummary = computed(() => ({
  create: importPreviewRows.value.filter((row) => row.validationStatus !== '错误' && row.action === 'create').length,
  update: importPreviewRows.value.filter((row) => row.validationStatus !== '错误' && row.action === 'update').length,
  skip: importPreviewRows.value.filter((row) => row.validationStatus !== '错误' && row.action === 'skip').length,
  error: importPreviewRows.value.filter((row) => row.validationStatus === '错误').length
}));

function openCreateCustomerForm() {
  createDialogVisible.value = true;
}

function normalizeText(value?: string) {
  return value?.trim().toLowerCase() ?? '';
}

function normalizePhone(value?: string) {
  return value?.replace(/\D/g, '') ?? '';
}

function getCustomerParentName(parentCustomerId?: number) {
  if (!parentCustomerId) return '';
  return customers.find((customer) => customer.id === parentCustomerId)?.customerName ?? '';
}

function addDuplicateMatch(
  matchMap: Map<number, DuplicateMatch>,
  customer: (typeof customers)[number],
  matchReason: string,
  severity: DuplicateMatchSeverity
) {
  const existing = matchMap.get(customer.id);

  if (existing) {
    if (!existing.matchReasons.includes(matchReason)) {
      existing.matchReasons.push(matchReason);
    }
    if (severity === 'strong') {
      existing.severity = 'strong';
    }
    return;
  }

  matchMap.set(customer.id, {
    customerId: customer.id,
    customerName: customer.customerName,
    matchReasons: [matchReason],
    ownerName: customer.ownerName,
    status: customer.status,
    severity
  });
}

function duplicateActionLabel(action?: DuplicateAction) {
  return duplicateActionOptions.find((option) => option.value === action)?.label ?? '继续创建';
}

function duplicateSeverityLabel(severity: DuplicateSeverity | DuplicateMatchSeverity) {
  if (severity === 'strong') return '强重复';
  if (severity === 'weak') return '弱匹配';
  if (severity === 'error') return '缺字段';
  return '未重复';
}

async function runDuplicateCheck() {
  if (resolvedDuplicateCheckSource.value === 'api') {
    await runApiDuplicateCheck();
    return;
  }

  runLocalDuplicateCheck();
}

function runLocalDuplicateCheck() {
  pendingCustomerPreview.value = null;

  const form = createCustomerForm.value;
  const customerName = normalizeText(form.customerName);
  const customerShortName = normalizeText(form.customerShortName);
  const parentCustomerName = normalizeText(form.parentCustomerName);
  const mobile = normalizePhone(form.mobile);
  const unifiedSocialCreditCode = normalizeText(form.unifiedSocialCreditCode);

  if (!customerName && !customerShortName && !mobile && !unifiedSocialCreditCode) {
    duplicateCheckResult.value = {
      severity: 'error',
      message: '请先填写客户名称、手机号或统一社会信用代码后再查重。',
      matches: [],
      suggestedAction: 'skip',
      selectedAction: 'skip'
    };
    return;
  }

  const matchMap = new Map<number, DuplicateMatch>();

  if (customerName) {
    customers.forEach((customer) => {
      if (normalizeText(customer.customerName) !== customerName) return;

      const existingParentName = normalizeText(getCustomerParentName(customer.parentCustomerId));
      if (parentCustomerName && existingParentName === parentCustomerName) {
        addDuplicateMatch(matchMap, customer, '客户名称 + 上级客户一致', 'strong');
        return;
      }

      if (!parentCustomerName) {
        addDuplicateMatch(matchMap, customer, '客户名称一致', 'strong');
      }
    });
  }

  if (mobile) {
    customers.forEach((customer) => {
      if (normalizePhone(customer.phone) === mobile) {
        addDuplicateMatch(matchMap, customer, '客户电话重复', 'strong');
      }
    });

    contacts.forEach((contact) => {
      if (normalizePhone(contact.mobile) !== mobile) return;
      const customer = customers.find((item) => item.id === contact.customerId);
      if (customer) {
        addDuplicateMatch(matchMap, customer, `联系人手机号重复（${contact.name}）`, 'strong');
      }
    });
  }

  if (unifiedSocialCreditCode) {
    customers.forEach((customer) => {
      if (normalizeText(customer.unifiedSocialCreditCode) === unifiedSocialCreditCode) {
        addDuplicateMatch(matchMap, customer, '统一社会信用代码一致', 'strong');
      }
    });
  }

  if (customerShortName) {
    customers.forEach((customer) => {
      if (normalizeText(customer.customerShortName) === customerShortName) {
        addDuplicateMatch(matchMap, customer, '客户简称相似', 'weak');
      }
    });
  }

  const matches = Array.from(matchMap.values()).sort((left, right) => {
    if (left.severity === right.severity) return left.customerId - right.customerId;
    return left.severity === 'strong' ? -1 : 1;
  });

  if (matches.length === 0) {
    duplicateCheckResult.value = {
      severity: 'none',
      message: '未发现重复，可以继续创建本地预览。',
      matches: [],
      suggestedAction: 'continue',
      selectedAction: 'continue'
    };
    return;
  }

  const hasStrongMatch = matches.some((match) => match.severity === 'strong');
  duplicateCheckResult.value = {
    severity: hasStrongMatch ? 'strong' : 'weak',
    message: hasStrongMatch
      ? '疑似重复客户：发现强重复，建议优先更新已有客户。'
      : '弱匹配：发现客户简称相似，建议人工确认后再继续。',
    matches,
    suggestedAction: hasStrongMatch ? 'update' : 'continue',
    selectedAction: hasStrongMatch ? 'update' : 'continue'
  };
}

async function runApiDuplicateCheck() {
  pendingCustomerPreview.value = null;

  try {
    const response = await (props.duplicateCheckApi ?? customersApi.checkCustomerDuplicate)(buildDuplicateCheckRequest());
    duplicateCheckResult.value = adaptApiDuplicateCheckResult(response);
  } catch (error) {
    duplicateCheckResult.value = {
      severity: 'error',
      message: `真实查重接口请求失败：${getErrorMessage(error)}`,
      matches: [],
      suggestedAction: 'skip',
      selectedAction: 'skip'
    };
  }
}

function buildDuplicateCheckRequest(): CustomerDuplicateCheckRequest {
  const form = createCustomerForm.value;
  const mobile = form.mobile.trim();

  return removeEmptyRequestFields({
    customerName: form.customerName.trim(),
    parentCustomerName: form.parentCustomerName.trim(),
    mobile,
    contactMobile: mobile,
    unifiedSocialCreditCode: form.unifiedSocialCreditCode.trim(),
    customerShortName: form.customerShortName.trim()
  });
}

function removeEmptyRequestFields(request: CustomerDuplicateCheckRequest): CustomerDuplicateCheckRequest {
  return Object.fromEntries(
    Object.entries(request).filter(([, value]) => value !== undefined && value !== '')
  ) as CustomerDuplicateCheckRequest;
}

function adaptApiDuplicateCheckResult(response: CustomerDuplicateCheckResponse): DuplicateCheckResult {
  const errorMatch = response.matches.find((match) => normalizeDuplicateLevel(match.duplicateLevel) === 'error');

  if (errorMatch) {
    return {
      severity: 'error',
      message: errorMatch.message || errorMatch.matchReasons?.join('、') || '请补充查重字段后再重试。',
      matches: [],
      suggestedAction: 'skip',
      selectedAction: 'skip'
    };
  }

  const matches: DuplicateMatch[] = response.matches.map((match) => {
    const severity: DuplicateMatchSeverity = normalizeDuplicateLevel(match.duplicateLevel) === 'weak' ? 'weak' : 'strong';

    return {
      customerId: match.customerId,
      customerName: match.customerName || '未命名客户',
      matchReasons: match.matchReasons?.length ? match.matchReasons : [match.message || '后端返回疑似重复客户'],
      ownerName: match.ownerName,
      status: match.status,
      severity
    };
  });

  if (matches.length === 0 || (!response.hasStrongDuplicate && !response.hasWeakDuplicate)) {
    return {
      severity: 'none',
      message: '真实接口查重：未发现重复，可以继续创建本地预览。',
      matches: [],
      suggestedAction: 'continue',
      selectedAction: 'continue'
    };
  }

  const hasStrongMatch = response.hasStrongDuplicate || matches.some((match) => match.severity === 'strong');

  return {
    severity: hasStrongMatch ? 'strong' : 'weak',
    message: hasStrongMatch
      ? '真实接口查重：发现强重复，建议优先更新已有客户。'
      : '真实接口查重：发现弱匹配，建议人工确认后再继续。',
    matches,
    suggestedAction: hasStrongMatch ? 'update' : 'continue',
    selectedAction: hasStrongMatch ? 'update' : 'continue'
  };
}

function normalizeDuplicateLevel(level?: string): DuplicateSeverity {
  const normalizedLevel = level?.toUpperCase();
  if (normalizedLevel === 'WEAK') return 'weak';
  if (normalizedLevel === 'ERROR') return 'error';
  if (normalizedLevel === 'STRONG') return 'strong';
  return 'strong';
}

function getErrorMessage(error: unknown) {
  return error instanceof Error ? error.message : '未知错误';
}

function setDuplicateAction(action: DuplicateAction) {
  if (!duplicateCheckResult.value) return;
  duplicateCheckResult.value.selectedAction = action;
}

function validateCreateCustomerForm() {
  const errors: Partial<Record<'customerName' | 'customerType', string>> = {};

  if (!createCustomerForm.value.customerName.trim()) {
    errors.customerName = '请填写客户名称';
  }

  if (!createCustomerForm.value.customerType) {
    errors.customerType = '请选择客户类型';
  }

  createCustomerErrors.value = errors;
  return Object.keys(errors).length === 0;
}

async function submitCreateCustomerForm() {
  if (!validateCreateCustomerForm()) return;

  if (!duplicateCheckResult.value) {
    await runDuplicateCheck();
  }

  if (duplicateCheckResult.value?.severity === 'error') return;

  if (duplicateCheckResult.value?.selectedAction === 'skip') {
    pendingCustomerPreview.value = null;
    return;
  }

  pendingCustomerPreview.value = {
    ...createCustomerForm.value,
    customerName: createCustomerForm.value.customerName.trim(),
    customerShortName: createCustomerForm.value.customerShortName.trim(),
    parentCustomerName: createCustomerForm.value.parentCustomerName.trim(),
    mobile: createCustomerForm.value.mobile.trim(),
    unifiedSocialCreditCode: createCustomerForm.value.unifiedSocialCreditCode.trim(),
    ownerName: createCustomerForm.value.ownerName.trim(),
    companyWechat: createCustomerForm.value.companyWechat.trim(),
    enterpriseWechat: createCustomerForm.value.enterpriseWechat.trim(),
    customerGroupWechat: createCustomerForm.value.customerGroupWechat.trim(),
    officialAccount: createCustomerForm.value.officialAccount.trim(),
    industry: createCustomerForm.value.industry.trim(),
    address: createCustomerForm.value.address.trim(),
    remark: createCustomerForm.value.remark.trim(),
    duplicateActionLabel: duplicateActionLabel(duplicateCheckResult.value?.selectedAction)
  };
}

function resetCreateCustomerForm() {
  createCustomerForm.value = emptyCreateCustomerForm();
  createCustomerErrors.value = {};
  pendingCustomerPreview.value = null;
  duplicateCheckResult.value = null;
}

function cancelCreateCustomerForm() {
  createDialogVisible.value = false;
  resetCreateCustomerForm();
}

function openImportPreview() {
  importDialogVisible.value = true;
}

function loadSampleImportRows() {
  selectedImportFileName.value = '客户导入示例.xlsx';
  importPreviewRows.value = [
    {
      id: 1,
      customerName: '武汉某水务公司',
      customerType: '公司',
      parentCustomerName: '',
      ownerName: '肖又兵',
      contactName: '王主任',
      mobile: '13800001111',
      wechat: 'wuhan-water-wang',
      unifiedSocialCreditCode: '91420100MAIMPORT01',
      customerSource: 'Excel导入',
      validationStatus: '正常',
      validationMessage: '未发现重复，建议创建新客户。',
      action: 'create'
    },
    {
      id: 2,
      customerName: '中心城水厂',
      customerType: '水厂',
      parentCustomerName: '龙城水务',
      ownerName: '侯志刚',
      contactName: '徐耀琳',
      mobile: '13713917218',
      wechat: 'xyl-water',
      unifiedSocialCreditCode: '',
      customerSource: 'Excel导入',
      validationStatus: '重复',
      validationMessage: '疑似重复客户：客户名称和上级客户与现有客户一致。',
      action: 'update'
    },
    {
      id: 3,
      customerName: '华中环保设备咨询客户',
      customerType: '公司',
      parentCustomerName: '',
      ownerName: '李敏',
      contactName: '陈经理',
      mobile: '13713917218',
      wechat: 'huazhong-consult',
      unifiedSocialCreditCode: '',
      customerSource: 'Excel导入',
      validationStatus: '重复',
      validationMessage: '手机号与已有联系人重复，请确认是否更新或跳过。',
      action: 'skip'
    },
    {
      id: 4,
      customerName: '',
      customerType: '水司',
      parentCustomerName: '龙岗水务集团',
      ownerName: '销售主管',
      contactName: '未知联系人',
      mobile: '',
      wechat: '',
      unifiedSocialCreditCode: '',
      customerSource: 'Excel导入',
      validationStatus: '错误',
      validationMessage: '客户名称缺失，无法导入。',
      action: 'skip'
    }
  ];
}

function resetImportPreview() {
  selectedImportFileName.value = '';
  importPreviewRows.value = [];
}

function closeImportPreview() {
  importDialogVisible.value = false;
  resetImportPreview();
}

function importStatusClass(status: ImportValidationStatus) {
  if (status === '正常') return 'status-ok';
  if (status === '重复') return 'status-warning';
  return 'status-error';
}
</script>

<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="brand">
        <el-icon size="26"><FolderOpened /></el-icon>
        <div>
          <strong>CRM</strong>
          <span>客户关系管理</span>
        </div>
      </div>

      <nav class="nav-list">
        <button
          v-for="module in modules"
          :key="module.key"
          :class="{ active: activeModule === module.key }"
          :data-test="module.testId"
          :data-testid="module.testId"
          type="button"
          @click="activeModule = module.key"
        >
          <el-icon><component :is="module.icon" /></el-icon>
          <span>{{ module.label }}</span>
        </button>
      </nav>
    </aside>

    <main class="content">
      <header class="page-header">
        <div>
          <p class="eyebrow">销售部门一期系统</p>
          <h1>{{ activeModuleInfo.label === '客户工作台' ? '客户关系管理工作台' : activeModuleInfo.label }}</h1>
          <p class="muted">{{ activeSubtitle }}</p>
        </div>
        <div class="header-actions">
          <el-button
            type="primary"
            :icon="Plus"
            data-test="open-create-customer-form"
            @click="openCreateCustomerForm"
          >
            新建客户
          </el-button>
          <el-button :icon="Upload" data-test="open-import-preview" @click="openImportPreview">导入 Excel</el-button>
        </div>
      </header>

      <section class="stats-grid">
        <div v-for="item in stats" :key="item.label" class="stat-card" :class="`tone-${item.tone}`">
          <el-icon size="22"><component :is="item.icon" /></el-icon>
          <div>
            <span>{{ item.label }}</span>
            <strong>{{ item.value }}</strong>
          </div>
        </div>
      </section>

      <CustomerWorkspace v-if="activeModule === 'customers'" />
      <ContactCenter v-else-if="activeModule === 'contacts'" />
      <OpportunityBoard v-else-if="activeModule === 'opportunities'" />
      <ActivityCenter v-else-if="activeModule === 'activities'" />
      <TaskApprovalDesk v-else-if="activeModule === 'approvals'" />
      <PublicPool v-else />

      <el-dialog v-model="createDialogVisible" title="新建客户" width="760px" :teleported="false">
        <form
          v-if="createDialogVisible"
          class="customer-create-form"
          data-test="create-customer-form"
          @submit.prevent="submitCreateCustomerForm"
        >
          <section class="form-section">
            <div class="form-section-heading">
              <strong>基础资料</strong>
              <span>当前仅在前端暂存，后端写接口稳定后再接入真实保存。</span>
            </div>
            <div class="form-grid">
              <label class="field">
                <span>客户名称 <em>*</em></span>
                <input
                  v-model="createCustomerForm.customerName"
                  data-test="create-customer-name"
                  type="text"
                  placeholder="例如：武汉新水务公司"
                />
                <small v-if="createCustomerErrors.customerName" class="field-error">
                  {{ createCustomerErrors.customerName }}
                </small>
              </label>

              <label class="field">
                <span>客户简称</span>
                <input
                  v-model="createCustomerForm.customerShortName"
                  data-test="create-customer-short-name"
                  type="text"
                  placeholder="例如：武汉新水务"
                />
              </label>

              <label class="field">
                <span>客户类型 <em>*</em></span>
                <select v-model="createCustomerForm.customerType" data-test="create-customer-type">
                  <option value="">请选择</option>
                  <option v-for="type in customerTypeOptions" :key="type" :value="type">{{ type }}</option>
                </select>
                <small v-if="createCustomerErrors.customerType" class="field-error">
                  {{ createCustomerErrors.customerType }}
                </small>
              </label>

              <label class="field">
                <span>上级客户</span>
                <input
                  v-model="createCustomerForm.parentCustomerName"
                  data-test="create-parent-customer"
                  list="parent-customer-options"
                  type="text"
                  placeholder="可选，支持集团 / 水司 / 水厂层级"
                />
                <datalist id="parent-customer-options">
                  <option v-for="customerName in parentCustomerOptions" :key="customerName" :value="customerName" />
                </datalist>
              </label>

              <label class="field">
                <span>手机号</span>
                <input
                  v-model="createCustomerForm.mobile"
                  data-test="create-mobile"
                  type="text"
                  placeholder="联系人或客户电话，用于本地查重"
                />
              </label>

              <label class="field">
                <span>统一社会信用代码</span>
                <input
                  v-model="createCustomerForm.unifiedSocialCreditCode"
                  data-test="create-credit-code"
                  type="text"
                  placeholder="若已知可填写，强匹配唯一识别"
                />
              </label>

              <label class="field">
                <span>负责人</span>
                <input
                  v-model="createCustomerForm.ownerName"
                  data-test="create-owner-name"
                  type="text"
                  placeholder="例如：李敏"
                />
              </label>

              <label class="field">
                <span>来源</span>
                <select v-model="createCustomerForm.customerSource" data-test="create-customer-source">
                  <option v-for="source in customerSourceOptions" :key="source" :value="source">{{ source }}</option>
                </select>
              </label>

              <label class="field">
                <span>状态</span>
                <select v-model="createCustomerForm.status" data-test="create-customer-status">
                  <option v-for="status in customerStatusOptions" :key="status" :value="status">{{ status }}</option>
                </select>
              </label>

              <label class="field">
                <span>行业</span>
                <input
                  v-model="createCustomerForm.industry"
                  data-test="create-industry"
                  type="text"
                  placeholder="例如：水务/环保"
                />
              </label>
            </div>
          </section>

          <section class="form-section duplicate-section">
            <div class="form-section-heading">
              <strong>客户查重</strong>
              <span>{{ duplicateCheckModeDescription }}</span>
            </div>
            <div class="duplicate-toolbar">
              <el-button type="primary" plain data-test="run-duplicate-check" @click="runDuplicateCheck">
                {{ duplicateCheckModeLabel }}
              </el-button>
              <span>检查客户名称 + 上级客户、手机号、统一社会信用代码和客户简称弱匹配。</span>
            </div>

            <div
              v-if="duplicateCheckResult"
              class="duplicate-result"
              :class="`severity-${duplicateCheckResult.severity}`"
              data-test="duplicate-check-result"
            >
              <div class="duplicate-result-header">
                <strong>{{ duplicateSeverityLabel(duplicateCheckResult.severity) }}</strong>
                <span>{{ duplicateCheckResult.message }}</span>
              </div>

              <div v-if="duplicateCheckResult.matches.length" class="duplicate-match-list">
                <article v-for="match in duplicateCheckResult.matches" :key="match.customerId" class="duplicate-match">
                  <div>
                    <strong>{{ match.customerName }}</strong>
                    <span>{{ duplicateSeverityLabel(match.severity) }}</span>
                  </div>
                  <p>{{ match.matchReasons.join('、') }}</p>
                  <small>负责人：{{ match.ownerName || '待分配' }} / 状态：{{ match.status || '未知' }}</small>
                </article>
              </div>

              <div v-if="duplicateCheckResult.severity !== 'error'" class="duplicate-actions">
                <span>建议动作：{{ duplicateActionLabel(duplicateCheckResult.suggestedAction) }}</span>
                <button
                  v-for="option in duplicateActionOptions"
                  :key="option.value"
                  type="button"
                  :class="{ active: duplicateCheckResult.selectedAction === option.value }"
                  :data-test="`duplicate-action-${option.value}`"
                  @click="setDuplicateAction(option.value)"
                >
                  {{ option.label }}
                </button>
              </div>

              <p
                v-if="duplicateCheckResult.selectedAction === 'skip'"
                class="duplicate-skip-note"
                data-test="duplicate-skip-note"
              >
                已选择跳过本次创建，提交时不会生成本地待保存预览。
              </p>
            </div>
          </section>

          <section class="form-section">
            <div class="form-section-heading">
              <strong>微信信息</strong>
              <span>一期先记录客户侧微信线索，后续由后端字段合同统一保存。</span>
            </div>
            <div class="form-grid">
              <label class="field">
                <span>公司微信</span>
                <input
                  v-model="createCustomerForm.companyWechat"
                  data-test="create-company-wechat"
                  type="text"
                  placeholder="公司微信或对公微信"
                />
              </label>
              <label class="field">
                <span>企业微信</span>
                <input
                  v-model="createCustomerForm.enterpriseWechat"
                  data-test="create-enterprise-wechat"
                  type="text"
                  placeholder="客户企业微信"
                />
              </label>
              <label class="field">
                <span>客户群</span>
                <input
                  v-model="createCustomerForm.customerGroupWechat"
                  data-test="create-customer-group-wechat"
                  type="text"
                  placeholder="例如：项目沟通群"
                />
              </label>
              <label class="field">
                <span>公众号</span>
                <input
                  v-model="createCustomerForm.officialAccount"
                  data-test="create-official-account"
                  type="text"
                  placeholder="客户公众号"
                />
              </label>
            </div>
          </section>

          <section class="form-section">
            <div class="form-section-heading">
              <strong>地址与备注</strong>
            </div>
            <div class="form-grid single-column">
              <label class="field">
                <span>地址</span>
                <input
                  v-model="createCustomerForm.address"
                  data-test="create-address"
                  type="text"
                  placeholder="省市区 + 详细地址"
                />
              </label>
              <label class="field">
                <span>备注</span>
                <textarea
                  v-model="createCustomerForm.remark"
                  data-test="create-remark"
                  rows="3"
                  placeholder="例如：客户来源、拜访背景、后续跟进方向"
                />
              </label>
            </div>
          </section>

          <section v-if="pendingCustomerPreview" class="pending-preview" data-test="create-customer-preview">
            <div>
              <strong>本地待保存预览</strong>
              <span>当前仅在前端暂存，没有请求后端接口。</span>
            </div>
            <dl>
              <div>
                <dt>客户</dt>
                <dd>{{ pendingCustomerPreview.customerName }} / {{ pendingCustomerPreview.customerShortName || '未填写简称' }}</dd>
              </div>
              <div>
                <dt>类型</dt>
                <dd>{{ pendingCustomerPreview.customerType }}</dd>
              </div>
              <div>
                <dt>上级客户</dt>
                <dd>{{ pendingCustomerPreview.parentCustomerName || '无' }}</dd>
              </div>
              <div>
                <dt>手机号</dt>
                <dd>{{ pendingCustomerPreview.mobile || '未填写' }}</dd>
              </div>
              <div>
                <dt>统一社会信用代码</dt>
                <dd>{{ pendingCustomerPreview.unifiedSocialCreditCode || '未填写' }}</dd>
              </div>
              <div>
                <dt>负责人</dt>
                <dd>{{ pendingCustomerPreview.ownerName || '待分配' }}</dd>
              </div>
              <div>
                <dt>处理动作</dt>
                <dd>{{ pendingCustomerPreview.duplicateActionLabel }}</dd>
              </div>
              <div>
                <dt>微信</dt>
                <dd>
                  {{ pendingCustomerPreview.companyWechat || pendingCustomerPreview.enterpriseWechat || pendingCustomerPreview.customerGroupWechat || pendingCustomerPreview.officialAccount || '未填写' }}
                </dd>
              </div>
              <div>
                <dt>备注</dt>
                <dd>{{ pendingCustomerPreview.remark || '无' }}</dd>
              </div>
            </dl>
          </section>

          <div class="form-actions">
            <el-button data-test="cancel-create-customer-form" @click="cancelCreateCustomerForm">取消</el-button>
            <el-button data-test="reset-create-customer-form" @click="resetCreateCustomerForm">重置</el-button>
            <el-button
              type="primary"
              native-type="submit"
              data-test="submit-create-customer-form"
              @click="submitCreateCustomerForm"
            >
              生成本地预览
            </el-button>
          </div>
        </form>
      </el-dialog>

      <el-dialog v-model="importDialogVisible" title="Excel 导入预览" width="980px" :teleported="false">
        <section v-if="importDialogVisible" class="import-preview" data-test="import-preview-panel">
          <div class="import-toolbar">
            <label class="file-prototype">
              <span>选择文件</span>
              <input type="file" accept=".xlsx,.xls,.csv" data-test="import-file-input" />
            </label>
            <el-button type="primary" data-test="load-import-sample" @click="loadSampleImportRows">
              加载示例数据
            </el-button>
            <span class="import-file-name">{{ selectedImportFileName || '暂未选择文件' }}</span>
          </div>

          <div class="import-summary">
            <div>
              <span>待创建</span>
              <strong>{{ importSummary.create }}</strong>
            </div>
            <div>
              <span>待更新</span>
              <strong>{{ importSummary.update }}</strong>
            </div>
            <div>
              <span>跳过</span>
              <strong>{{ importSummary.skip }}</strong>
            </div>
            <div>
              <span>错误</span>
              <strong>{{ importSummary.error }}</strong>
            </div>
          </div>

          <p class="import-note">
            当前仅做前端导入预览，不解析真实 Excel，不写入客户资料，也不请求后端接口。
            本地查重规则：客户名称 + 上级客户、手机号、统一社会信用代码为强匹配，客户简称为弱匹配。
          </p>

          <div v-if="importPreviewRows.length === 0" class="import-empty">
            点击“加载示例数据”查看导入前检查、重复提示和处理选择。
          </div>

          <div v-else class="import-table-wrap">
            <table class="import-table">
              <thead>
                <tr>
                  <th>客户名称</th>
                  <th>客户类型</th>
                  <th>上级客户</th>
                  <th>负责人</th>
                  <th>联系人</th>
                  <th>手机号</th>
                  <th>微信</th>
                  <th>来源</th>
                  <th>校验状态</th>
                  <th>处理动作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="row in importPreviewRows" :key="row.id">
                  <td>{{ row.customerName || '未填写' }}</td>
                  <td>{{ row.customerType || '未填写' }}</td>
                  <td>{{ row.parentCustomerName || '无' }}</td>
                  <td>{{ row.ownerName || '待分配' }}</td>
                  <td>{{ row.contactName || '未填写' }}</td>
                  <td>{{ row.mobile || '未填写' }}</td>
                  <td>{{ row.wechat || '未填写' }}</td>
                  <td>{{ row.customerSource }}</td>
                  <td>
                    <span class="status-pill" :class="importStatusClass(row.validationStatus)">
                      {{ row.validationStatus }}
                    </span>
                    <small>{{ row.validationMessage }}</small>
                  </td>
                  <td>
                    <select
                      v-model="row.action"
                      class="action-select"
                      :data-test="`import-action-${row.id}`"
                      :disabled="row.validationStatus === '错误'"
                    >
                      <option v-for="option in importActionOptions" :key="option.value" :value="option.value">
                        {{ option.label }}
                      </option>
                    </select>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <div class="form-actions">
            <el-button data-test="close-import-preview" @click="closeImportPreview">关闭</el-button>
            <el-button data-test="reset-import-preview" @click="resetImportPreview">重置</el-button>
            <el-button type="primary" disabled>确认导入（后端未接入）</el-button>
          </div>
        </section>
      </el-dialog>
    </main>
  </div>
</template>

<style scoped>
.app-shell {
  display: grid;
  grid-template-columns: 248px minmax(0, 1fr);
  min-height: 100vh;
}

.sidebar {
  background: #101827;
  color: #f8fafc;
  min-width: 0;
  padding: 24px 18px;
}

.brand {
  display: flex;
  gap: 12px;
  align-items: center;
  min-height: 52px;
}

.brand strong,
.brand span {
  display: block;
}

.brand span {
  margin-top: 2px;
  color: #a7b4c8;
  font-size: 13px;
}

.nav-list {
  display: grid;
  gap: 8px;
  margin-top: 28px;
  min-width: 0;
}

.nav-list button {
  align-items: center;
  appearance: none;
  background: transparent;
  border: 0;
  border-radius: 6px;
  color: #cbd5e1;
  cursor: pointer;
  display: flex;
  gap: 10px;
  padding: 11px 12px;
  text-align: left;
}

.nav-list button:hover {
  background: #172338;
}

.nav-list .active {
  background: #2563eb;
  color: #fff;
}

.content {
  padding: 26px 30px 40px;
  min-width: 0;
}

.page-header {
  align-items: center;
  display: flex;
  justify-content: space-between;
  gap: 24px;
}

.eyebrow {
  color: #2563eb;
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0;
  margin: 0 0 4px;
}

h1 {
  font-size: 28px;
  line-height: 1.2;
  margin: 0 0 8px;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(7, minmax(0, 1fr));
  gap: 14px;
  margin: 24px 0;
}

.stat-card {
  align-items: center;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  display: flex;
  gap: 12px;
  min-height: 82px;
  padding: 16px;
}

.stat-card span,
.stat-card strong {
  display: block;
}

.stat-card span {
  color: #64748b;
  font-size: 13px;
}

.stat-card strong {
  font-size: 24px;
  margin-top: 2px;
}

.tone-blue :deep(.el-icon) {
  color: #2563eb;
}

.tone-green :deep(.el-icon) {
  color: #059669;
}

.tone-orange :deep(.el-icon) {
  color: #d97706;
}

.tone-purple :deep(.el-icon) {
  color: #7c3aed;
}

.tone-cyan :deep(.el-icon) {
  color: #0891b2;
}

.tone-red :deep(.el-icon) {
  color: #dc2626;
}

.tone-slate :deep(.el-icon) {
  color: #475569;
}

.dialog-copy {
  line-height: 1.8;
}

.dialog-copy p {
  margin: 0 0 10px;
}

.dialog-copy ol {
  margin: 0;
  padding-left: 20px;
}

.customer-create-form {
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

.form-grid.single-column {
  grid-template-columns: 1fr;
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

.duplicate-section {
  background: #fbfdff;
}

.duplicate-toolbar {
  align-items: center;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.duplicate-toolbar span {
  color: #64748b;
  font-size: 13px;
  line-height: 1.5;
}

.duplicate-result {
  border: 1px solid #bfdbfe;
  border-radius: 8px;
  display: grid;
  gap: 12px;
  margin-top: 14px;
  padding: 14px;
}

.duplicate-result.severity-none {
  background: #f0fdf4;
  border-color: #bbf7d0;
}

.duplicate-result.severity-weak {
  background: #fffbeb;
  border-color: #fde68a;
}

.duplicate-result.severity-strong {
  background: #fff7ed;
  border-color: #fed7aa;
}

.duplicate-result.severity-error {
  background: #fef2f2;
  border-color: #fecaca;
}

.duplicate-result-header {
  display: grid;
  gap: 4px;
}

.duplicate-result-header strong {
  color: #111827;
  font-size: 15px;
}

.duplicate-result-header span {
  color: #475569;
  font-size: 13px;
  line-height: 1.5;
}

.duplicate-match-list {
  display: grid;
  gap: 10px;
}

.duplicate-match {
  background: rgba(255, 255, 255, 0.72);
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 8px;
  display: grid;
  gap: 6px;
  padding: 10px;
}

.duplicate-match div {
  align-items: center;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.duplicate-match strong {
  color: #111827;
  font-size: 14px;
}

.duplicate-match div span {
  background: #e0f2fe;
  border-radius: 999px;
  color: #075985;
  font-size: 12px;
  font-weight: 700;
  padding: 2px 8px;
}

.duplicate-match p,
.duplicate-match small {
  color: #475569;
  font-size: 13px;
  line-height: 1.5;
  margin: 0;
  overflow-wrap: anywhere;
}

.duplicate-actions {
  align-items: center;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.duplicate-actions > span {
  color: #374151;
  font-size: 13px;
  font-weight: 700;
  margin-right: 2px;
}

.duplicate-actions button {
  appearance: none;
  background: #fff;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  color: #334155;
  cursor: pointer;
  font: inherit;
  padding: 7px 10px;
}

.duplicate-actions button.active {
  background: #2563eb;
  border-color: #2563eb;
  color: #fff;
}

.duplicate-skip-note {
  color: #92400e;
  font-size: 13px;
  line-height: 1.5;
  margin: 0;
}

.pending-preview {
  background: #f8fafc;
  border: 1px solid #bfdbfe;
  border-radius: 8px;
  display: grid;
  gap: 12px;
  padding: 14px;
}

.pending-preview > div {
  display: grid;
  gap: 2px;
}

.pending-preview strong {
  color: #1d4ed8;
  font-size: 15px;
}

.pending-preview span {
  color: #475569;
  font-size: 13px;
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
  margin-bottom: 2px;
}

.pending-preview dd {
  color: #111827;
  font-size: 14px;
  margin: 0;
  overflow-wrap: anywhere;
}

.form-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: flex-end;
}

.import-preview {
  display: grid;
  gap: 16px;
}

.import-toolbar {
  align-items: end;
  display: grid;
  gap: 12px;
  grid-template-columns: minmax(190px, 1fr) auto minmax(160px, 0.8fr);
}

.file-prototype {
  display: grid;
  gap: 6px;
  min-width: 0;
}

.file-prototype span {
  color: #374151;
  font-size: 13px;
  font-weight: 700;
}

.file-prototype input {
  border: 1px dashed #94a3b8;
  border-radius: 6px;
  box-sizing: border-box;
  padding: 8px;
  width: 100%;
}

.import-file-name {
  color: #64748b;
  font-size: 13px;
  overflow-wrap: anywhere;
}

.import-summary {
  display: grid;
  gap: 10px;
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.import-summary div {
  background: #f8fafc;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 12px;
}

.import-summary span,
.import-summary strong {
  display: block;
}

.import-summary span {
  color: #64748b;
  font-size: 13px;
}

.import-summary strong {
  color: #111827;
  font-size: 22px;
  margin-top: 2px;
}

.import-note {
  background: #eff6ff;
  border: 1px solid #bfdbfe;
  border-radius: 8px;
  color: #1e40af;
  font-size: 13px;
  line-height: 1.6;
  margin: 0;
  padding: 10px 12px;
}

.import-empty {
  border: 1px dashed #cbd5e1;
  border-radius: 8px;
  color: #64748b;
  padding: 24px;
  text-align: center;
}

.import-table-wrap {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  overflow-x: auto;
  width: 100%;
}

.import-table {
  border-collapse: collapse;
  min-width: 980px;
  width: 100%;
}

.import-table th,
.import-table td {
  border-bottom: 1px solid #e5e7eb;
  color: #111827;
  font-size: 13px;
  padding: 10px;
  text-align: left;
  vertical-align: top;
}

.import-table th {
  background: #f8fafc;
  color: #475569;
  font-weight: 700;
  white-space: nowrap;
}

.import-table td small {
  color: #64748b;
  display: block;
  line-height: 1.5;
  margin-top: 4px;
  max-width: 230px;
}

.status-pill {
  border-radius: 999px;
  display: inline-flex;
  font-size: 12px;
  font-weight: 700;
  padding: 2px 8px;
}

.status-ok {
  background: #dcfce7;
  color: #166534;
}

.status-warning {
  background: #fef3c7;
  color: #92400e;
}

.status-error {
  background: #fee2e2;
  color: #991b1b;
}

.action-select {
  border: 1px solid #d1d5db;
  border-radius: 6px;
  color: #111827;
  font: inherit;
  min-width: 82px;
  padding: 7px 8px;
}

@media (max-width: 1180px) {
  .app-shell {
    grid-template-columns: minmax(0, 1fr);
  }

  .sidebar {
    padding: 16px;
  }

  .brand {
    min-height: auto;
  }

  .nav-list {
    display: flex;
    gap: 8px;
    margin-top: 16px;
    overflow-x: auto;
    padding-bottom: 4px;
    width: 100%;
  }

  .nav-list button {
    flex: 0 0 auto;
    min-width: 118px;
  }

  .content {
    padding: 20px 16px 32px;
  }

  .page-header {
    align-items: flex-start;
    display: grid;
  }

  .header-actions {
    flex-wrap: wrap;
  }

  .stats-grid {
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .stats-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  h1 {
    font-size: 24px;
  }

  .stat-card {
    min-height: 76px;
    padding: 12px;
  }

  .form-grid,
  .pending-preview dl {
    grid-template-columns: 1fr;
  }

  .import-toolbar,
  .import-summary {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 430px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }

  .form-section {
    padding: 12px;
  }

  .form-actions {
    display: grid;
  }
}
</style>
