package com.telecom.billing.serice;

import com.telecom.billing.client.PlanClient;
import com.telecom.billing.client.ResilientPlanClient;
import com.telecom.billing.client.ResilientSubscriptionClient;
import com.telecom.billing.client.SubscriptionClient;
import com.telecom.billing.dto.PlanResponse;
import com.telecom.billing.dto.SubscriptionResponse;
import com.telecom.billing.entity.Bill;
import com.telecom.billing.entity.IdempotencyRecord;
import com.telecom.billing.entity.UsageSummary;
import com.telecom.billing.exception.BillNotFoundException;
import com.telecom.billing.exception.IdempotencyConflictException;
import com.telecom.billing.repository.BillRepository;
import com.telecom.billing.repository.IdempotencyRepository;
import com.telecom.billing.repository.UsageSummaryRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

@Service
public class BillService {

    private final BillRepository billRepository;
    private final UsageSummaryRepository usageSummaryRepository;
    private final ResilientSubscriptionClient resilientSubscriptionClient;
    private final ResilientPlanClient resilientPlanClient;

    @Value("${billing.rates.extra-data-per-gb}")
    private BigDecimal extraDataRate;

    @Value("${billing.rates.extra-call-per-minute}")
    private BigDecimal extraCallRate;

    @Value("${billing.rates.extra-sms-per-message}")
    private BigDecimal extraSmsRate;
    @Value("${billing.tax.gst-percentage}")
    private BigDecimal gstPercentage;

    private final IdempotencyRepository idempotencyRepository;
    private final IdempotencyService idempotencyService;

    public BillService(
            BillRepository billRepository,
            UsageSummaryRepository usageSummaryRepository,
            ResilientSubscriptionClient resilientSubscriptionClient,
            ResilientPlanClient resilientPlanClient,
            IdempotencyRepository idempotencyRepository,
            IdempotencyService idempotencyService) {

        this.billRepository = billRepository;
        this.usageSummaryRepository = usageSummaryRepository;
        this.resilientSubscriptionClient = resilientSubscriptionClient;
        this.resilientPlanClient = resilientPlanClient;
        this.idempotencyRepository = idempotencyRepository;
        this.idempotencyService = idempotencyService;
    }
    @Transactional
    public Bill generateBill(Long subscriptionId, String billingMonth, String idempotencyKey){
        String requestHash = idempotencyService.generateRequestHash(
                subscriptionId,
                billingMonth
        );
        if (idempotencyKey == null
                || idempotencyKey.isBlank()
                || idempotencyKey.length() > 100) {
            throw new IllegalArgumentException(
                    "Idempotency-Key must contain between 1 and 100 characters"
            );
        }
        Optional<IdempotencyRecord> existingRecord =
                idempotencyRepository.findByIdempotencyKey(idempotencyKey);
        if(existingRecord.isPresent()){
            IdempotencyRecord record = existingRecord.get();
            if (!record.getRequestHash().equals(requestHash)) {
                throw new IdempotencyConflictException(
                        "The same Idempotency-Key cannot be used for a different request."
                );
            }
            if ("COMPLETED".equals(record.getStatus())) {
                return billRepository.findById(record.getBillId())
                        .orElseThrow(() -> new IllegalStateException(
                                "Bill associated with idempotency key was not found"
                        ));
            }
            throw new IdempotencyConflictException(
                    "This request is still being processed. Please retry shortly."
            );
        }

        try {
            YearMonth.parse(billingMonth);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Invalid billing month. Expected format: yyyy-MM"
            );
        }

        SubscriptionResponse subscription =
                resilientSubscriptionClient.getSubscriptionById(subscriptionId);
        //  Validate subscription status
        if (!"ACTIVE".equalsIgnoreCase(subscription.status())) {
            throw new RuntimeException("Subscription is not active");
        }
        PlanResponse plan = resilientPlanClient.getPlanById(subscription.planId());
        //  Validate plan status
        if (!"ACTIVE".equalsIgnoreCase(plan.status())) {
            throw new RuntimeException("Plan is not active");
        }
        //  Check whether bill already exists
        var existingBill =
                billRepository.findByCustomerIdAndSubscriptionIdAndBillingMonth(
                        subscription.customerId(),
                        subscriptionId,
                        billingMonth
                );

        if (existingBill.isPresent()) {
            Bill bill = existingBill.get();

            saveCompletedIdempotencyRecord(
                    idempotencyKey,
                    requestHash,
                    bill.getId()
            );
            return bill;
        }
        //Fetch monthly usage summary
        UsageSummary usageSummary=
                usageSummaryRepository
                .findByCustomerIdAndSubscriptionIdAndBillingMonth(
                        subscription.customerId(),
                        subscriptionId,
                        billingMonth
                    ).orElse(null);

        BigDecimal extraData = BigDecimal.ZERO;
        BigDecimal extraCalls = BigDecimal.ZERO;
        BigDecimal extraSms = BigDecimal.ZERO;
        if(usageSummary!=null) {
            // Data calculation
            BigDecimal dataUsed = usageSummary.getTotalDataGb();
            BigDecimal dataLimit =
                    BigDecimal.valueOf(plan.dataLimitGb());
            BigDecimal extraDataUsage =
                    dataUsed.subtract(dataLimit).max(BigDecimal.ZERO);

            extraData = extraDataUsage.multiply(extraDataRate);
            //Call Caluclation
            BigDecimal callsUsed = usageSummary.getTotalCallMinutes();
            BigDecimal callLimit =
                    BigDecimal.valueOf(plan.callingMinutes());

            BigDecimal extraCallUsage =
                    callsUsed.subtract(callLimit).max(BigDecimal.ZERO);

            extraCalls = extraCallUsage.multiply(extraCallRate);

            // sms calculation
            long extraSmsCount =
                    Math.max(usageSummary.getTotalSms() - plan.smsLimit(), 0);
            extraSms = BigDecimal.valueOf(extraSmsCount)
                    .multiply(extraSmsRate);
        }

            BigDecimal planCharge = plan.price();

        // Calculate subtotal before tax
        BigDecimal subtotal = planCharge
                .add(extraData)
                .add(extraCalls)
                .add(extraSms)
                .setScale(2, RoundingMode.HALF_UP);

// Calculate GST amount
        BigDecimal taxAmount = subtotal
                .multiply(gstPercentage)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

// Calculate final amount including tax
        BigDecimal totalAmount = subtotal
                .add(taxAmount)
                .setScale(2, RoundingMode.HALF_UP);
            //  Create bill
            Bill bill = new Bill();

            bill.setCustomerId(subscription.customerId());
            bill.setSubscriptionId(subscriptionId);
            bill.setBillingMonth(billingMonth);

            bill.setPlanCharge(planCharge);
            bill.setExtraDataCharge(extraData);
            bill.setExtraCallCharge(extraCalls);
            bill.setExtraSmsCharge(extraSms);

            bill.setSubtotal(subtotal);
            bill.setTaxPercentage(gstPercentage);
            bill.setTaxAmount(taxAmount);
            bill.setTotalAmount(totalAmount);
            bill.setStatus("GENERATED");
            bill.setCreatedAt(LocalDateTime.now());

            Bill savedBill = billRepository.save(bill);

            saveCompletedIdempotencyRecord(
                    idempotencyKey,
                    requestHash,
                    savedBill.getId()
            );

            return savedBill;

        }


    private void saveCompletedIdempotencyRecord(
            String idempotencyKey,
            String requestHash,
            Long billId
    ) {
        IdempotencyRecord record = new IdempotencyRecord();

        record.setIdempotencyKey(idempotencyKey);
        record.setRequestHash(requestHash);
        record.setStatus("COMPLETED");
        record.setBillId(billId);
        record.setCreatedAt(LocalDateTime.now());
        record.setCompletedAt(LocalDateTime.now());

        idempotencyRepository.save(record);
    }

    public Bill getBillById(Long id) {
        return billRepository.findById(id)
                .orElseThrow(() ->
                        new BillNotFoundException("Bill not found with id: " + id)
                );
    }
    public List<Bill> getBillsByCustomerId(Long customerId) {
        return billRepository.findByCustomerId(customerId);
    }
}