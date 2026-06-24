package com.company.crm.publicpool;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "crm.customer.repository", havingValue = "mysql", matchIfMissing = true)
public class MysqlPublicPoolRepository implements PublicPoolRepository {

    private final PublicPoolMapper publicPoolMapper;

    public MysqlPublicPoolRepository(PublicPoolMapper publicPoolMapper) {
        this.publicPoolMapper = publicPoolMapper;
    }

    @Override
    public List<PublicPoolCustomerDto> findCurrentPublicPoolCustomers() {
        return publicPoolMapper.findCurrentPublicPoolCustomers();
    }
}
