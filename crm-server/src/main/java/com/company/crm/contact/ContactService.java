package com.company.crm.contact;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class ContactService {

    private final ContactRepository contactRepository;

    public ContactService(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    public List<ContactListItemDto> getContacts(Long customerId, String keyword) {
        return contactRepository.findContacts(customerId, keyword);
    }
}
