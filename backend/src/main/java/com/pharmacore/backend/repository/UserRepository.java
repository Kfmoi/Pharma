package com.pharmacore.backend.repository;

import com.pharmacore.backend.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @Query("select u from User u join fetch u.pharmacy where u.email = :email")
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByPharmacyIdOrderByNameAsc(Long pharmacyId);
}
