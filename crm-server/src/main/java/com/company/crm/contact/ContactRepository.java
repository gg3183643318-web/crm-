package com.company.crm.contact;

import java.util.List;

public interface ContactRepository {

    List<ContactListItemDto> findContacts(Long customerId, String keyword);
}
