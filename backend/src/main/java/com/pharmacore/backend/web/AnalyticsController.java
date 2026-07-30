package com.pharmacore.backend.web;

import com.pharmacore.backend.dto.AnalyticsSummaryResponse;
import com.pharmacore.backend.security.AppUserPrincipal;
import com.pharmacore.backend.service.AnalyticsService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/summary")
    public AnalyticsSummaryResponse summary(@AuthenticationPrincipal AppUserPrincipal principal) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        return analyticsService.summary(pharmacyId);
    }
}
