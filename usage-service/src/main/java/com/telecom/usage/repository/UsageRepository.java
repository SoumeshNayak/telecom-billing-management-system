package com.telecom.usage.repository;

import com.telecom.usage.entity.Usage;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;

public interface UsageRepository extends JpaRepository<Usage,Long> {
    List<Usage> findByCustomerId(Long customerId);

    List<Usage> findBySubscriptionId(Long subscriptionId);
}
