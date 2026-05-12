package com.attraction.hospitalproject.config;

import com.attraction.hospitalproject.model.Doctor;
import com.attraction.hospitalproject.model.Role;
import com.attraction.hospitalproject.model.User;
import com.attraction.hospitalproject.model.Specialty;
import com.attraction.hospitalproject.repository.DoctorRepository;
import com.attraction.hospitalproject.repository.UserRepository;
import com.attraction.hospitalproject.repository.SpecialtyRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean
    public CommandLineRunner seedUsers(UserRepository userRepository,
                                       DoctorRepository doctorRepository,
                                       SpecialtyRepository specialtyRepository,
                                       PasswordEncoder passwordEncoder) {
        return args -> {
            seedSpecialties(specialtyRepository);

            Specialty defaultSpecialty = specialtyRepository.findByName("Nội tổng quát")
                    .orElse(null);

            seedDoctorUsers(userRepository, doctorRepository, passwordEncoder, specialtyRepository, defaultSpecialty);

            if (!userRepository.existsByUsername("admin")) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("Admin@123"));
                admin.setRole(Role.ADMIN);
                userRepository.save(admin);
            }
        };
    }

    private void seedSpecialties(SpecialtyRepository specialtyRepository) {
        String[][] specialties = new String[][]{
                {"Nội tổng quát", "Khám tổng quát"},
                {"Ngoại khoa", "Phẫu thuật và thủ thuật"},
                {"Nhi khoa", "Chăm sóc trẻ em"},
                {"Tai mũi họng", "Chuyên khoa tai mũi họng"}
        };
        for (String[] spec : specialties) {
            String name = spec[0];
            if (specialtyRepository.findByName(name).isEmpty()) {
                specialtyRepository.save(new Specialty(name, spec[1]));
            }
        }
    }

    private void seedDoctorUsers(UserRepository userRepository,
                                 DoctorRepository doctorRepository,
                                 PasswordEncoder passwordEncoder,
                                 SpecialtyRepository specialtyRepository,
                                 Specialty defaultSpecialty) {
        String[][] doctors = new String[][]{
                {"doctor01", "Bác sĩ Lê Minh", "Nội tổng quát"},
                {"doctor02", "Bác sĩ Trần Anh", "Ngoại khoa"},
                {"doctor03", "Bác sĩ Nguyễn Lan", "Nhi khoa"},
                {"doctor04", "Bác sĩ Phạm Huy", "Tai mũi họng"},
                {"doctor05", "Bác sĩ Võ Mai", "Nội tổng quát"}
        };

        for (String[] data : doctors) {
            String username = data[0];
            String fullName = data[1];
            String specialtyName = data[2];
            if (userRepository.existsByUsername(username)) {
                continue;
            }
            User doctorUser = new User();
            doctorUser.setUsername(username);
            doctorUser.setPassword(passwordEncoder.encode("Doctor@123"));
            doctorUser.setRole(Role.DOCTOR);
            User savedDoctorUser = userRepository.save(doctorUser);

            Specialty specialty = specialtyRepository.findByName(specialtyName)
                    .orElse(defaultSpecialty);

            Doctor doctor = new Doctor();
            doctor.setFullName(fullName);
            doctor.setSpecialty(specialtyName);
            doctor.setSpecialtyEntity(specialty);
            doctor.setUser(savedDoctorUser);
            doctorRepository.save(doctor);
        }
    }
}
