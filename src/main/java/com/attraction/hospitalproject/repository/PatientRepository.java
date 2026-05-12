package com.attraction.hospitalproject.repository;

import com.attraction.hospitalproject.model.Patient;
import com.attraction.hospitalproject.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByUser(User user);
}
