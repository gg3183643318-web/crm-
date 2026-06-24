import type { ActivityRecord, ApprovalRequest, Contact, Customer, CustomerTreeNode, Opportunity, TaskItem } from './types';

export type CustomerNodeKind = 'organization' | 'realCustomer';

export interface CustomerNodeKindSignals {
  contactCustomerIds?: Set<number>;
  activityCustomerIds?: Set<number>;
  opportunityCustomerIds?: Set<number>;
  taskCustomerIds?: Set<number>;
  approvalCustomerIds?: Set<number>;
  publicPoolCustomerIds?: Set<number>;
}

export interface CustomerNodeSignalSource {
  customers?: Customer[];
  contacts?: Contact[];
  activities?: ActivityRecord[];
  opportunities?: Opportunity[];
  tasks?: TaskItem[];
  approvals?: ApprovalRequest[];
}

export function buildCustomerTree(customers: Customer[]): CustomerTreeNode[] {
  const nodes = new Map<number, CustomerTreeNode>();

  for (const customer of customers) {
    nodes.set(customer.id, { ...customer, children: [] });
  }

  const roots: CustomerTreeNode[] = [];

  for (const node of nodes.values()) {
    if (node.parentCustomerId && nodes.has(node.parentCustomerId)) {
      nodes.get(node.parentCustomerId)!.children.push(node);
    } else {
      roots.push(node);
    }
  }

  return roots;
}

export function flattenCustomerTree(nodes: CustomerTreeNode[]): CustomerTreeNode[] {
  const result: CustomerTreeNode[] = [];
  const visit = (node: CustomerTreeNode) => {
    result.push(node);
    node.children.forEach(visit);
  };
  nodes.forEach(visit);
  return result;
}

export function getCustomerNodeKind(customer: Customer, signals: CustomerNodeKindSignals = {}): CustomerNodeKind {
  if (signals.contactCustomerIds?.has(customer.id)) return 'realCustomer';
  if (signals.activityCustomerIds?.has(customer.id)) return 'realCustomer';
  if (signals.opportunityCustomerIds?.has(customer.id)) return 'realCustomer';
  if (signals.taskCustomerIds?.has(customer.id)) return 'realCustomer';
  if (signals.approvalCustomerIds?.has(customer.id)) return 'realCustomer';
  if (signals.publicPoolCustomerIds?.has(customer.id)) return 'realCustomer';

  return 'organization';
}

export function getRealCustomers(customers: Customer[], signals: CustomerNodeKindSignals = {}) {
  return customers.filter((customer) => getCustomerNodeKind(customer, signals) === 'realCustomer');
}

export function buildCustomerNodeSignals(source: CustomerNodeSignalSource): CustomerNodeKindSignals {
  return {
    contactCustomerIds: new Set(source.contacts?.map((contact) => contact.customerId) ?? []),
    activityCustomerIds: new Set(source.activities?.map((activity) => activity.customerId) ?? []),
    opportunityCustomerIds: new Set(source.opportunities?.map((opportunity) => opportunity.customerId) ?? []),
    taskCustomerIds: new Set(source.tasks?.map((task) => task.customerId) ?? []),
    approvalCustomerIds: new Set(source.approvals?.map((approval) => approval.customerId) ?? []),
    publicPoolCustomerIds: new Set(
      source.customers
        ?.filter((customer) => customer.status === '公海' || customer.status === '待分配' || customer.status === '待接收')
        .map((customer) => customer.id) ?? []
    )
  };
}
