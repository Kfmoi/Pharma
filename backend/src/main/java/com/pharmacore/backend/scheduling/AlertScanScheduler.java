package com.pharmacore.backend.scheduling;

import com.pharmacore.backend.service.AlertService;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AlertScanScheduler {

    private final AlertService alertService;

    public AlertScanScheduler(AlertService alertService) {
        this.alertService = alertService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        alertService.scanAllPharmacies();
    }

    @Scheduled(fixedRate = 60 * 60 * 1000)
    public void scanHourly() {
        alertService.scanAllPharmacies();
    }
}
