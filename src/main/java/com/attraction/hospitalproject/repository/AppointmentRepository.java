package com.attraction.hospitalproject.repository;

import com.attraction.hospitalproject.model.Appointment;
import com.attraction.hospitalproject.model.AppointmentStatus;
import com.attraction.hospitalproject.model.Doctor;
import com.attraction.hospitalproject.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    boolean existsByDoctorAndScheduledAt(Doctor doctor, LocalDateTime scheduledAt);

    List<Appointment> findByDoctorAndStatusOrderByScheduledAtAsc(Doctor doctor, AppointmentStatus status);

    List<Appointment> findByPatientOrderByScheduledAtDesc(Patient patient);

    // Tác dụng: Kiểm tra doctor có lịch khám không (mọi status)
    List<Appointment> findByDoctor(Doctor doctor);
}
