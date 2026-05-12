package com.attraction.hospitalproject.repository;

import com.attraction.hospitalproject.model.Doctor;
import com.attraction.hospitalproject.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    Optional<Doctor> findByUser(User user);

    List<Doctor> findBySpecialtyEntityId(Long specialtyId);
}
