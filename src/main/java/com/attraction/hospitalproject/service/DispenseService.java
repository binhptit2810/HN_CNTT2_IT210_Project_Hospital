package com.attraction.hospitalproject.service;

import com.attraction.hospitalproject.model.Prescription;
import com.attraction.hospitalproject.model.PrescriptionDetail;
import com.attraction.hospitalproject.model.PrescriptionStatus;
import com.attraction.hospitalproject.repository.MedicineRepository;
import com.attraction.hospitalproject.repository.PrescriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/*
 * DispenseService - Xử lý phát thuốc từ đơn thuốc
 * Tác dụng: Lấy danh sách đơn chờ phát, xác nhận phát, từ chối phát, kiểm tra tồn kho
 */
@Service
public class DispenseService {
    private final PrescriptionRepository prescriptionRepository;
    private final MedicineRepository medicineRepository;

    public DispenseService(PrescriptionRepository prescriptionRepository,
                           MedicineRepository medicineRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.medicineRepository = medicineRepository;
    }


     // Tác dụng: Lấy danh sách đơn thuốc chờ phát (status = CHO_PHAT)
    public List<Prescription> getPendingPrescriptions() {
        return prescriptionRepository.findByStatusOrderByCreatedAtAsc(PrescriptionStatus.CHO_PHAT);
    }


     // Tác dụng: Lấy lịch sử đơn thuốc (đã phát hoặc bị từ chối)

    public List<Prescription> getHistoryPrescriptions() {
        return prescriptionRepository.findByStatusInOrderByCreatedAtDesc(
                Arrays.asList(PrescriptionStatus.DA_PHAT, PrescriptionStatus.TU_CHOI));
    }


     // Tác dụng: Lấy thông tin đơn thuốc từ ID (kèm chi tiết thuốc)
    public Prescription getById(Long id) {
        return prescriptionRepository.findWithDetailsById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn thuốc."));
    }


     // Tác dụng: Xác nhận phát thuốc
    // @Transactional: Đảm bảo tất cả thay đổi được commit cùng lúc

    @Transactional
    public void confirmDispense(Long prescriptionId) {
        Prescription prescription = prescriptionRepository.findWithDetailsById(prescriptionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn thuốc."));

        // Kiểm tra status
        if (prescription.getStatus() != PrescriptionStatus.CHO_PHAT) {
            throw new RuntimeException("Đơn thuốc không ở trạng thái chờ cấp phát.");
        }
        // Kiểm tra có chi tiết thuốc
        if (prescription.getDetails() == null || prescription.getDetails().isEmpty()) {
            throw new RuntimeException("Đơn thuốc không có thuốc để cấp phát.");
        }

        // Bước 1: Kiểm tra tồn kho cho tất cả thuốc
        for (PrescriptionDetail detail : prescription.getDetails()) {
            int qty = detail.getQuantity() == null ? 0 : detail.getQuantity();
            if (qty <= 0) {
                continue; // Skip nếu quantity <= 0
            }
            int stock = detail.getMedicine().getStock() == null ? 0 : detail.getMedicine().getStock();
            // Nếu tồn kho < quantity cần phát → lỗi
            if (stock < qty) {
                throw new RuntimeException("Không đủ tồn kho cho thuốc: " + detail.getMedicine().getName());
            }
        }

        // Bước 2: Cập nhật tồn kho (trừ đi số lượng phát)
        for (PrescriptionDetail detail : prescription.getDetails()) {
            int qty = detail.getQuantity() == null ? 0 : detail.getQuantity();
            if (qty <= 0) {
                continue;
            }
            var medicine = detail.getMedicine();
            int stock = medicine.getStock() == null ? 0 : medicine.getStock();
            // Cập nhật tồn kho
            medicine.setStock(stock - qty);
            medicineRepository.save(medicine);
        }

        // Bước 3: Đổi status đơn từ CHO_PHAT → DA_PHAT
        prescription.setStatus(PrescriptionStatus.DA_PHAT);
        prescriptionRepository.save(prescription);
    }

    /*
    Tác dụng: Từ chối cấp phát đơn
     @Transactional: Đảm bảo atomicity
     */
    @Transactional
    public void rejectDispense(Long prescriptionId) {
        Prescription prescription = prescriptionRepository.findWithDetailsById(prescriptionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn thuốc."));
        // Kiểm tra status
        if (prescription.getStatus() != PrescriptionStatus.CHO_PHAT) {
            throw new RuntimeException("Đơn thuốc không ở trạng thái chờ cấp phát.");
        }
        // Đổi status thành TU_CHOI (từ chối)
        prescription.setStatus(PrescriptionStatus.TU_CHOI);
        prescriptionRepository.save(prescription);
    }
}
