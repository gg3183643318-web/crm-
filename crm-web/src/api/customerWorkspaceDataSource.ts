import { buildCustomerTree } from '../domain/customerGraph';
import { activityRecords, approvals, contacts, customers, opportunities, tasks } from '../domain/demoData';
import type { CustomerWorkspaceData } from './customerWorkspaceData';
import { loadCustomerWorkspaceData } from './customerWorkspaceData';

export type CustomerWorkspaceDataSource = 'mock' | 'api';

export interface LoadCustomerWorkspaceDataBySourceOptions {
  source?: CustomerWorkspaceDataSource;
  mockData?: CustomerWorkspaceData;
  apiLoader?: (customerId: number) => Promise<CustomerWorkspaceData>;
  useRealApi?: boolean;
}

export async function loadCustomerWorkspaceDataBySource(
  customerId: number,
  options: LoadCustomerWorkspaceDataBySourceOptions = {}
): Promise<CustomerWorkspaceData> {
  const source = resolveDataSource(options);

  if (source === 'api') {
    const apiLoader = options.apiLoader ?? loadCustomerWorkspaceData;
    return apiLoader(customerId);
  }

  return options.mockData ?? loadMockCustomerWorkspaceData(customerId);
}

function resolveDataSource(options: LoadCustomerWorkspaceDataBySourceOptions): CustomerWorkspaceDataSource {
  if (options.source) return options.source;
  if (options.useRealApi !== undefined) return options.useRealApi ? 'api' : 'mock';
  return import.meta.env.VITE_CRM_USE_REAL_API === 'true' ? 'api' : 'mock';
}

function loadMockCustomerWorkspaceData(customerId: number): CustomerWorkspaceData {
  const selectedCustomer = customers.find((customer) => customer.id === customerId) ?? customers[0];

  return {
    customerTree: buildCustomerTree(customers),
    customer: selectedCustomer,
    contacts: contacts.filter((contact) => contact.customerId === selectedCustomer.id),
    activities: activityRecords.filter((activity) => activity.customerId === selectedCustomer.id),
    opportunities: opportunities.filter((opportunity) => opportunity.customerId === selectedCustomer.id),
    tasks: tasks.filter((task) => task.customerId === selectedCustomer.id),
    approvals: approvals.filter((approval) => approval.customerId === selectedCustomer.id)
  };
}
