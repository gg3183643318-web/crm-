package com.company.crm.publicpool;

import java.util.List;

public interface PublicPoolRepository {

    List<PublicPoolCustomerDto> findCurrentPublicPoolCustomers();
}
