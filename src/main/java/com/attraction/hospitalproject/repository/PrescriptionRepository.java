package com.attraction.hospitalproject.repository;

import com.attraction.hospitalproject.model.Prescription;
import com.attraction.hospitalproject.model.PrescriptionStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    @EntityGraph(attributePaths = {"details", "details.medicine", "appointment", "appointment.patient"})
    List<Prescription> findByStatusOrderByCreatedAtAsc(PrescriptionStatus status);

    @EntityGraph(attributePaths = {"details", "details.medicine", "appointment", "appointment.patient"})
    List<Prescription> findByStatusInOrderByCreatedAtDesc(Collection<PrescriptionStatus> statuses);

    @EntityGraph(attributePaths = {"details", "details.medicine", "appointment", "appointment.patient"})
    Optional<Prescription> findWithDetailsById(Long id);
}
