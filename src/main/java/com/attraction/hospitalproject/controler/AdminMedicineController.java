package com.attraction.hospitalproject.controler;

import com.attraction.hospitalproject.model.Medicine;
import com.attraction.hospitalproject.service.MedicineService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/*
     AdminMedicineController - Quản lý thuốc
     Thêm, sửa, xóa, xem danh sách thuốc
 */
@Controller
@RequestMapping("/admin/medicines")
public class AdminMedicineController {
    private final MedicineService medicineService;

    public AdminMedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }
      // Hiển thị danh sách tất cả thuốc
    @GetMapping
    public String list(Model model) {
        model.addAttribute("medicines", medicineService.findAll());
        return "admin/medicines/list";
    }
     // Hiển thị form tạo thuốc mới
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("medicine", new Medicine());
        model.addAttribute("isEdit", false);
        return "admin/medicines/form";
    }
    // Xử lý tạo thuốc mới
    @PostMapping
    public String create(@ModelAttribute Medicine medicine, Model model) {
        try {
            medicineService.save(medicine);
            return "redirect:/admin/medicines";
        } catch (RuntimeException ex) {
            // Nếu có lỗi (validation, constraint...) thì quay lại form
            model.addAttribute("medicine", medicine);
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("isEdit", false);
            return "admin/medicines/form";
        }
    }
     // Tác dụng: Hiển thị form sửa thuốc
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("medicine", medicineService.getById(id));
        model.addAttribute("isEdit", true);
        return "admin/medicines/form";
    }
     // Xử lý cập nhật thông tin thuốc
    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Medicine medicine, Model model) {
        try {
            medicine.setId(id);
            medicineService.save(medicine);
            return "redirect:/admin/medicines";
        } catch (RuntimeException ex) {
            // Lỗi: quay lại form
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("isEdit", true);
            return "admin/medicines/form";
        }
    }
     // Xóa thuốc
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        medicineService.delete(id);
        return "redirect:/admin/medicines";
    }
}

