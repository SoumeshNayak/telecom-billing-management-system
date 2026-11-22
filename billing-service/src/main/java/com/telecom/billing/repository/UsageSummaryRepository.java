
package com.telecom.billing.repository;

import com.telecom.billing.entity.UsageSummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsageSummaryRepository
        extends JpaRepository<UsageSummary, Long> {

    Optional<UsageSummary> findByCustomerIdAndSubscriptionIdAndBillingMonth(
            Long customerId,
            Long subscriptionId,
            String billingMonth
    );
}
