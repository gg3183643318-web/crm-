package com.company.crm.publicpool;

import com.company.crm.common.response.ApiResponse;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public-pool")
public class PublicPoolController {

    private final PublicPoolService publicPoolService;

    public PublicPoolController(PublicPoolService publicPoolService) {
        this.publicPoolService = publicPoolService;
    }

    @GetMapping("/customers")
    public ApiResponse<List<PublicPoolCustomerDto>> customers() {
        return ApiResponse.success(publicPoolService.getCustomers());
    }
}
