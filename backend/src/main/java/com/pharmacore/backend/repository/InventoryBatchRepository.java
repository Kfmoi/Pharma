package com.pharmacore.backend.repository;

import com.pharmacore.backend.domain.InventoryBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface InventoryBatchRepository extends JpaRepository<InventoryBatch, Long> {

    @Query("select b from InventoryBatch b join fetch b.medication where b.pharmacy.id = :pharmacyId")
    List<InventoryBatch> findByPharmacyId(Long pharmacyId);

    long countByPharmacyId(Long pharmacyId);

    @Query("select count(b) from InventoryBatch b where b.pharmacy.id = :pharmacyId and b.quantity <= b.reorderThreshold")
    long countLowStock(Long pharmacyId);
}
