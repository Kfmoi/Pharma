package com.pharmacore.backend.web;

import com.pharmacore.backend.dto.InventoryBatchRequest;
import com.pharmacore.backend.dto.InventoryBatchResponse;
import com.pharmacore.backend.security.AppUserPrincipal;
import com.pharmacore.backend.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public List<InventoryBatchResponse> list(@AuthenticationPrincipal AppUserPrincipal principal,
                                              @RequestParam(required = false, defaultValue = "false") boolean lowStockOnly) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        List<com.pharmacore.backend.domain.InventoryBatch> batches = lowStockOnly
                ? inventoryService.lowStockForPharmacy(pharmacyId)
                : inventoryService.listForPharmacy(pharmacyId);
        return batches.stream().map(InventoryBatchResponse::from).toList();
    }

    @PostMapping
    public ResponseEntity<InventoryBatchResponse> create(@AuthenticationPrincipal AppUserPrincipal principal,
                                                           @Valid @RequestBody InventoryBatchRequest request) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        var batch = inventoryService.create(pharmacyId, request);
        return ResponseEntity.ok(InventoryBatchResponse.from(batch));
    }
}
