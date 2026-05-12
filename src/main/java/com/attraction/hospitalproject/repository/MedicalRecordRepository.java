package com.attraction.hospitalproject.repository;

import com.attraction.hospitalproject.model.MedicalRecord;
import com.attraction.hospitalproject.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
    List<MedicalRecord> findByAppointmentPatientOrderByAppointmentScheduledAtDesc(Patient patient);
}

