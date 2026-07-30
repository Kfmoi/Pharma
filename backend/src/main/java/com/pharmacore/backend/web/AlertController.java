package com.pharmacore.backend.web;

import com.pharmacore.backend.dto.AlertResponse;
import com.pharmacore.backend.security.AppUserPrincipal;
import com.pharmacore.backend.service.AlertService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public List<AlertResponse> listOpen(@AuthenticationPrincipal AppUserPrincipal principal) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        return alertService.listOpen(pharmacyId).stream().map(AlertResponse::from).toList();
    }

    @PostMapping("/{id}/resolve")
    public AlertResponse resolve(@AuthenticationPrincipal AppUserPrincipal principal, @PathVariable Long id) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        return AlertResponse.from(alertService.resolve(pharmacyId, id));
    }

    @PostMapping("/scan")
    public List<AlertResponse> scanNow(@AuthenticationPrincipal AppUserPrincipal principal) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        alertService.scanPharmacy(pharmacyId);
        return alertService.listOpen(pharmacyId).stream().map(AlertResponse::from).toList();
    }
}
