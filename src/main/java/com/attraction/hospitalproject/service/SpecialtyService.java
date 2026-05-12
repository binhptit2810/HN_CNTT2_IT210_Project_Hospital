package com.attraction.hospitalproject.service;

import com.attraction.hospitalproject.model.Specialty;
import com.attraction.hospitalproject.repository.SpecialtyRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/*
 * SpecialtyService - Xử lý CRUD cho Specialty (Chuyên khoa)
 * Tác dụng: Thêm, sửa, xóa, tìm chuyên khoa
 */
@Service
public class SpecialtyService {
    private final SpecialtyRepository specialtyRepository;

    public SpecialtyService(SpecialtyRepository specialtyRepository) {
        this.specialtyRepository = specialtyRepository;
    }


     //Tác dụng: Lấy danh sách tất cả chuyên khoa

    public List<Specialty> findAll() {
        return specialtyRepository.findAll();
    }
     //Tác dụng: Lấy chuyên khoa từ ID

    public Specialty getById(Long id) {
        return specialtyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyên khoa."));
    }


      // Tác dụng: Tìm chuyên khoa từ tên

    public Optional<Specialty> findByName(String name) {
        return specialtyRepository.findByName(name);
    }


     // Tác dụng: Lưu chuyên khoa mới hoặc cập nhật

    public Specialty save(Specialty specialty) {
        return specialtyRepository.save(specialty);
    }

    // Tác dụng: Xóa chuyên khoa
    public void deleteById(Long id) {
        specialtyRepository.deleteById(id);
    }
}
