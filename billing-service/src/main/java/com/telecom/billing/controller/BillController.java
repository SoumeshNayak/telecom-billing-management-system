package com.telecom.billing.controller;

import com.telecom.billing.entity.Bill;
import com.telecom.billing.serice.BillService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bills")
public class BillController {

    private final BillService billService;

    public BillController(BillService billService) {
        this.billService = billService;
    }

    @PostMapping("/generate/{subscriptionId}")
    public Bill generateBill(
            @PathVariable Long subscriptionId,
            @RequestParam String billingMonth,
            @RequestHeader("Idempotency-Key") String idempotencyKey) {

        return billService.generateBill(subscriptionId, billingMonth,idempotencyKey);
    }
    @GetMapping("/{id}")
    public Bill getBillById(@PathVariable Long id) {
        return billService.getBillById(id);
    }
    @GetMapping("/customer/{customerId}")
    public List<Bill> getBillsByCustomerId(
            @PathVariable Long customerId) {

        return billService.getBillsByCustomerId(customerId);
    }

}