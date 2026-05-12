package com.attraction.hospitalproject.repository;

import com.attraction.hospitalproject.model.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    boolean existsByName(String name);
}

