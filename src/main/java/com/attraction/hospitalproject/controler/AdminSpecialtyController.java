package com.attraction.hospitalproject.controler;

import com.attraction.hospitalproject.model.Specialty;
import com.attraction.hospitalproject.repository.DoctorRepository;
import com.attraction.hospitalproject.service.SpecialtyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


// AdminSpecialtyController - Quản lý chuyên khoa
// Thêm, xóa, xem danh sách chuyên khoa

@Controller
@RequestMapping("/admin/specialties")
public class AdminSpecialtyController {
    private final SpecialtyService specialtyService;
    private final DoctorRepository doctorRepository;

    public AdminSpecialtyController(SpecialtyService specialtyService, DoctorRepository doctorRepository) {
        this.specialtyService = specialtyService;
        this.doctorRepository = doctorRepository;
    }

     // Hiển thị danh sách chuyên khoa và form thêm chuyên khoa

    @GetMapping
    public String list(Model model) {
        model.addAttribute("specialties", specialtyService.findAll());
        // Chỉ thêm specialty object nếu chưa có trong model
        // Điều này để tránh mất dữ liệu khi form có lỗi validation
        if (!model.containsAttribute("specialty")) {
            model.addAttribute("specialty", new Specialty());
        }
        return "admin/specialties/list";
    }
     // Tác dụng: Xử lý tạo chuyên khoa mới
    @PostMapping
    public String create(@ModelAttribute Specialty specialty, Model model) {
        // Bước 1 & 2: Trim tên và kiểm tra không trống
        String trimmedName = specialty.getName() == null ? "" : specialty.getName().trim();
        if (trimmedName.isEmpty()) {
            model.addAttribute("specialty", specialty);
            model.addAttribute("specialties", specialtyService.findAll());
            model.addAttribute("error", "Tên chuyên khoa không được để trống.");
            return "admin/specialties/list";
        }
        // Bước 3: Kiểm tra tên không trùng lặp
        if (specialtyService.findByName(trimmedName).isPresent()) {
            model.addAttribute("specialty", specialty);
            model.addAttribute("specialties", specialtyService.findAll());
            model.addAttribute("error", "Chuyên khoa đã tồn tại.");
            return "admin/specialties/list";
        }
        // Bước 4: Lưu chuyên khoa mới
        specialty.setName(trimmedName);
        // Trim description cũng (nếu có)
        specialty.setDescription(specialty.getDescription() == null ? "" : specialty.getDescription().trim());
        specialtyService.save(specialty);

        // Thêm thành công: reset form và hiện thông báo
        model.addAttribute("specialty", new Specialty());
        model.addAttribute("specialties", specialtyService.findAll());
        model.addAttribute("success", "Thêm chuyên khoa thành công.");
        return "admin/specialties/list";
    }


     // Tác dụng: Xóa chuyên khoa

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        // Kiểm tra xem chuyên khoa có bác sĩ không
        if (!doctorRepository.findBySpecialtyEntityId(id).isEmpty()) {
            // Có bác sĩ → không được xóa
            redirectAttributes.addFlashAttribute("error", "Không thể xóa chuyên khoa đang có bác sĩ.");
            return "redirect:/admin/specialties";
        }
        // Không có bác sĩ → xóa chuyên khoa
        specialtyService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Xóa chuyên khoa thành công.");
        return "redirect:/admin/specialties";
    }
}

