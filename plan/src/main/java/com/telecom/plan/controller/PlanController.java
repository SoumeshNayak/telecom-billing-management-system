
package com.telecom.plan.controller;

import com.telecom.plan.entity.Plan;
import com.telecom.plan.service.PlanService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plans")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @PostMapping
    public Plan createPlan(@RequestBody Plan plan) {
        return planService.createPlan(plan);
    }

    @GetMapping
    public List<Plan> getAllPlans() {
        return planService.getAllPlans();
    }

    @GetMapping("/{id}")
    public Plan getPlanById(@PathVariable Long id) {
        return planService.getPlanById(id);
    }
    @PutMapping("/{id}")
    public Plan updatePlan(
            @PathVariable Long id,
            @RequestBody Plan plan) {

        return planService.updatePlan(id, plan);
    }
}
