package com.attraction.hospitalproject.service;

import com.attraction.hospitalproject.model.MedicalRecord;
import com.attraction.hospitalproject.model.Patient;
import com.attraction.hospitalproject.model.User;
import com.attraction.hospitalproject.repository.MedicalRecordRepository;
import com.attraction.hospitalproject.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/*
 * MedicalRecordService - Xử lý hồ sơ y tế của bệnh nhân
 * Tác dụng: Lấy danh sách hồ sơ khám (diagnosis + notes + thuốc)
 */
@Service
public class MedicalRecordService {
    private final MedicalRecordRepository medicalRecordRepository;
    private final PatientRepository patientRepository;

    public MedicalRecordService(MedicalRecordRepository medicalRecordRepository,
                                PatientRepository patientRepository) {
        this.medicalRecordRepository = medicalRecordRepository;
        this.patientRepository = patientRepository;
    }


      // Tác dụng: Lấy danh sách hồ sơ y tế (MedicalRecord) của bệnh nhân


    public List<MedicalRecord> getHistory(User user) {
        Patient patient = patientRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bệnh nhân."));
        // Lấy hồ sơ khám, ordered by appointment time descending (mới nhất trước)
        return medicalRecordRepository.findByAppointmentPatientOrderByAppointmentScheduledAtDesc(patient);
    }
}
