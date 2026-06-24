package com.company.crm.contact;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "crm.customer.repository", havingValue = "mysql", matchIfMissing = true)
public class MysqlContactRepository implements ContactRepository {

    private final ContactMapper contactMapper;

    public MysqlContactRepository(ContactMapper contactMapper) {
        this.contactMapper = contactMapper;
    }

    @Override
    public List<ContactListItemDto> findContacts(Long customerId, String keyword) {
        return contactMapper.findContacts(customerId, keyword);
    }
}
