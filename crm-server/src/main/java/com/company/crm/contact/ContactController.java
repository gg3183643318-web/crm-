package com.company.crm.contact;

import com.company.crm.common.response.ApiResponse;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping
    public ApiResponse<List<ContactListItemDto>> list(
        @RequestParam(required = false) Long customerId,
        @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.success(contactService.getContacts(customerId, keyword));
    }
}
