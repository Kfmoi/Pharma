package com.pharmacore.backend.web;

import com.pharmacore.backend.dto.UserRequest;
import com.pharmacore.backend.dto.UserResponse;
import com.pharmacore.backend.security.AppUserPrincipal;
import com.pharmacore.backend.service.UserManagementService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserManagementService userManagementService;

    public UserController(UserManagementService userManagementService) {
        this.userManagementService = userManagementService;
    }

    @GetMapping
    public List<UserResponse> list(@AuthenticationPrincipal AppUserPrincipal principal) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        return userManagementService.listForPharmacy(pharmacyId).stream().map(UserResponse::from).toList();
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@AuthenticationPrincipal AppUserPrincipal principal,
                                                @Valid @RequestBody UserRequest request) {
        Long pharmacyId = principal.getUser().getPharmacy().getId();
        return ResponseEntity.ok(UserResponse.from(userManagementService.create(pharmacyId, request)));
    }
}
