package com.attraction.hospitalproject.service;

import com.attraction.hospitalproject.model.Medicine;
import com.attraction.hospitalproject.repository.MedicineRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/*
 * MedicineService - Xử lý CRUD và validation cho Medicine (Thuốc)
 * Tác dụng: Thêm, sửa, xóa, tìm thuốc với validation
 */
@Service
public class MedicineService {
    private final MedicineRepository medicineRepository;

    public MedicineService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

     // Tác dụng: Lấy danh sách tất cả thuốc
    public List<Medicine> findAll() {
        return medicineRepository.findAll();
    }

     // Tác dụng: Lấy thuốc từ ID
    public Medicine getById(Long id) {
        return medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc."));
    }


     // Tác dụng: Lưu thuốc mới hoặc cập nhật thông tin
    public Medicine save(Medicine medicine) {
        // Trim và kiểm tra tên
        String name = medicine.getName() == null ? "" : medicine.getName().trim();
        if (name.isBlank()) {
            throw new RuntimeException("Tên thuốc không được để trống.");
        }
        medicine.setName(name);

        // Kiểm tra stock (nếu null hoặc âm thì set = 0)
        if (medicine.getStock() == null || medicine.getStock() < 0) {
            medicine.setStock(0);
        }

        // Kiểm tra price không được null
        if (medicine.getPrice() == null) {
            throw new RuntimeException("Giá thuốc không được để trống.");
        }

        return medicineRepository.save(medicine);
    }


     // Tác dụng: Xóa thuốc

    public void delete(Long id) {
        medicineRepository.deleteById(id);
    }
}
