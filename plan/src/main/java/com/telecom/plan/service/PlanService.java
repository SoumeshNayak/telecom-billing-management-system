
package com.telecom.plan.service;

import com.telecom.plan.entity.Plan;
import com.telecom.plan.exception.PlanNotFoundException;
import com.telecom.plan.repository.PlanRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;

@Service
public class PlanService {

    private final PlanRepository planRepository;

    public PlanService(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    public Plan createPlan(Plan plan) {
        return planRepository.save(plan);
    }

    public List<Plan> getAllPlans() {
        return planRepository.findAll();
    }
    @Cacheable(value = "plans", key = "#id")
    public Plan getPlanById(Long id) {
        System.out.println("Fetching plan from MySQL...");
        return planRepository.findById(id)
                .orElseThrow(() ->
                        new PlanNotFoundException("Plan not found with ID: " + id));
    }
    @CacheEvict(value = "plans", key = "#id")
    public Plan updatePlan(Long id, Plan updatedPlan) {

        Plan existingPlan = planRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Plan not found with ID: " + id));

        existingPlan.setPlanName(updatedPlan.getPlanName());
        existingPlan.setPrice(updatedPlan.getPrice());
        existingPlan.setDataLimitGb(updatedPlan.getDataLimitGb());
        existingPlan.setCallingMinutes(updatedPlan.getCallingMinutes());
        existingPlan.setSmsLimit(updatedPlan.getSmsLimit());
        existingPlan.setValidityDays(updatedPlan.getValidityDays());
        existingPlan.setStatus(updatedPlan.getStatus());

        return planRepository.save(existingPlan);
    }
}
