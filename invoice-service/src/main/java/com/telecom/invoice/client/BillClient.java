package com.telecom.invoice.client;

import com.telecom.invoice.dto.BillResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "billing-service")
public interface BillClient {

    @GetMapping("/api/bills/{id}")
    BillResponse getBillById(@PathVariable("id") Long id);

}