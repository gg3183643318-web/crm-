package com.company.crm.publicpool;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class PublicPoolService {

    private final PublicPoolRepository publicPoolRepository;

    public PublicPoolService(PublicPoolRepository publicPoolRepository) {
        this.publicPoolRepository = publicPoolRepository;
    }

    public List<PublicPoolCustomerDto> getCustomers() {
        return publicPoolRepository.findCurrentPublicPoolCustomers();
    }
}
