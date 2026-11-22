
package com.telecom.billing.repository;

import com.telecom.billing.entity.ProcessedUsageEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedUsageEventRepository
        extends JpaRepository<ProcessedUsageEvent, Long> {

    boolean existsByEventId(String eventId);
}
