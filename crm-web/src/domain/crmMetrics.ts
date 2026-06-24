import type { ApprovalRequest, ApprovalStatus, Customer, Opportunity, OpportunityStage } from './types';
import { getRealCustomers, type CustomerNodeKindSignals } from './customerGraph';

export const opportunityStages: OpportunityStage[] = [
  '初步接洽 10%',
  '需求确定',
  '方案/报价',
  '谈判审核',
  '赢单'
];

export function getOpportunityStageSummary(opportunities: Opportunity[]) {
  return opportunityStages.map((stage) => {
    const stageOpportunities = opportunities.filter((opportunity) => opportunity.stage === stage);
    const amount = stageOpportunities.reduce((sum, opportunity) => sum + (opportunity.amount ?? 0), 0);
    return {
      stage,
      count: stageOpportunities.length,
      amount
    };
  });
}

export function getPublicPoolCustomers(customers: Customer[], signals: CustomerNodeKindSignals = {}) {
  const publicPoolCustomerIds =
    signals.publicPoolCustomerIds ??
    new Set(
      customers
        .filter((customer) => customer.status === '公海' || customer.status === '待分配' || customer.status === '待接收')
        .map((customer) => customer.id)
    );

  return getRealCustomers(customers, { ...signals, publicPoolCustomerIds }).filter(
    (customer) => customer.status === '公海' || customer.status === '待分配'
  );
}

export function getSalespersonHoldings(customers: Customer[], signals: CustomerNodeKindSignals = {}) {
  const counts = new Map<string, number>();

  for (const customer of getRealCustomers(customers, signals)) {
    if (!customer.ownerName) continue;
    counts.set(customer.ownerName, (counts.get(customer.ownerName) ?? 0) + 1);
  }

  return [...counts.entries()]
    .map(([ownerName, customerCount]) => ({ ownerName, customerCount }))
    .sort((left, right) => left.ownerName.localeCompare(right.ownerName, 'zh-Hans-CN'));
}

export function getApprovalSummary(approvals: ApprovalRequest[]) {
  const initial: Record<ApprovalStatus, number> = {
    待审批: 0,
    已通过: 0,
    已驳回: 0,
    已撤回: 0
  };

  const counts = approvals.reduce((result, approval) => {
    result[approval.status] += 1;
    return result;
  }, initial);

  return {
    pending: counts.待审批,
    approved: counts.已通过,
    rejected: counts.已驳回
  };
}
