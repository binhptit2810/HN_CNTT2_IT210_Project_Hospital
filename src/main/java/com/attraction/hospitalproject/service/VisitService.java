package com.attraction.hospitalproject.service;

import com.attraction.hospitalproject.model.*;
import com.attraction.hospitalproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/*
 * VisitService - Xử lý ghi lại kết quả khám (Visit/MedicalRecord) và kê đơn thuốc
 * Tác dụng: Ghi lại diagnosis, notes, tạo đơn thuốc, cập nhật trạng thái lịch từ CHO_KHAM → DA_KHAM
 */
@Service
public class VisitService {
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final MedicineRepository medicineRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final PrescriptionRepository prescriptionRepository;

    public VisitService(AppointmentRepository appointmentRepository,
                        DoctorRepository doctorRepository,
                        MedicineRepository medicineRepository,
                        MedicalRecordRepository medicalRecordRepository,
                        PrescriptionRepository prescriptionRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.medicineRepository = medicineRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.prescriptionRepository = prescriptionRepository;
    }


     // Tác dụng: Ghi lại kết quả khám
    @Transactional
    public void recordVisit(User doctorUser, Long appointmentId, String diagnosis, String notes,
                            List<Long> medicineIds, List<Integer> quantities, List<String> instructions) {
        // Lấy bác sĩ, throw exception nếu không tìm
        Doctor doctor = doctorRepository.findByUser(doctorUser)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bác sĩ."));
        // Lấy lịch hẹn, throw exception nếu không tìm
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch hẹn."));

        // Kiểm tra bác sĩ này có quyền xử lý lịch hẹn không
        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new RuntimeException("Bạn không có quyền xử lý lịch hẹn này.");
        }
        // Kiểm tra lịch phải ở trạng thái CHO_KHAM
        if (appointment.getStatus() != AppointmentStatus.CHO_KHAM) {
            throw new RuntimeException("Lịch hẹn không ở trạng thái chờ khám.");
        }

        // Bước 1: Tạo MedicalRecord (ghi lại diagnosis + notes)
        MedicalRecord record = new MedicalRecord();
        record.setAppointment(appointment);
        record.setDiagnosis(diagnosis == null ? "" : diagnosis.trim());
        record.setNotes(notes == null ? "" : notes.trim());
        medicalRecordRepository.save(record);

        // Bước 2: Tạo Prescription (đơn thuốc)
        Prescription prescription = new Prescription();
        prescription.setAppointment(appointment);
        prescription.setStatus(PrescriptionStatus.CHO_PHAT); // Trạng thái chờ phát
        prescription.setCreatedAt(LocalDateTime.now());

        // Tạo danh sách chi tiết đơn (PrescriptionDetail)
        List<PrescriptionDetail> details = new ArrayList<>();
        for (int i = 0; i < medicineIds.size(); i++) {
            Long medicineId = medicineIds.get(i);
            Integer quantity = quantities.get(i);
            String usage = instructions.get(i);

            // Skip nếu medicineId null hoặc quantity <= 0
            if (medicineId == null || quantity == null || quantity <= 0) {
                continue;
            }

            // Lấy Medicine, throw exception nếu không tìm
            Medicine medicine = medicineRepository.findById(medicineId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc."));

            // Tạo PrescriptionDetail
            PrescriptionDetail detail = new PrescriptionDetail();
            detail.setPrescription(prescription);
            detail.setMedicine(medicine);
            detail.setQuantity(quantity);
            detail.setUsageInstruction(usage == null ? "" : usage.trim());
            details.add(detail);
        }

        // Thêm chi tiết vào đơn thuốc
        prescription.setDetails(details);
        prescriptionRepository.save(prescription);

        // Bước 3: Cập nhật Appointment status từ CHO_KHAM → DA_KHAM
        appointment.setStatus(AppointmentStatus.DA_KHAM);
        appointmentRepository.save(appointment);
    }
}
