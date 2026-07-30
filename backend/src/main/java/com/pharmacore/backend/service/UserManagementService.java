package com.pharmacore.backend.service;

import com.pharmacore.backend.domain.Pharmacy;
import com.pharmacore.backend.domain.User;
import com.pharmacore.backend.dto.UserRequest;
import com.pharmacore.backend.repository.PharmacyRepository;
import com.pharmacore.backend.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class UserManagementService {

    private final UserRepository userRepository;
    private final PharmacyRepository pharmacyRepository;
    private final PasswordEncoder passwordEncoder;

    public UserManagementService(UserRepository userRepository, PharmacyRepository pharmacyRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.pharmacyRepository = pharmacyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> listForPharmacy(Long pharmacyId) {
        return userRepository.findByPharmacyIdOrderByNameAsc(pharmacyId);
    }

    public User create(Long pharmacyId, UserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DataIntegrityViolationException("Email already registered");
        }
        Pharmacy pharmacy = pharmacyRepository.findById(pharmacyId)
                .orElseThrow(() -> new NoSuchElementException("Pharmacy not found: " + pharmacyId));

        User user = new User();
        user.setPharmacy(pharmacy);
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        return userRepository.save(user);
    }
}
