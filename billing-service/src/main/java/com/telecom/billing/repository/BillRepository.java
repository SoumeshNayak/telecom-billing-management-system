
package com.telecom.billing.repository;

import com.telecom.billing.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {

    Optional<Bill> findByCustomerIdAndSubscriptionIdAndBillingMonth(
            Long customerId,
            Long subscriptionId,
            String billingMonth
    );

    List<Bill> findByCustomerId(Long customerId);
}
