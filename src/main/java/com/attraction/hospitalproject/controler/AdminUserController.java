package com.attraction.hospitalproject.controler;

import com.attraction.hospitalproject.model.Role;
import com.attraction.hospitalproject.model.User;
import com.attraction.hospitalproject.service.UserService;
import com.attraction.hospitalproject.service.SpecialtyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    @Autowired
    private UserService userService;

    @Autowired
    private SpecialtyService specialtyService;

    /*
     Tác dụng: Hiển thị danh sách TẤT CẢ người dùng
     Request: GET /admin/users
     */
    @GetMapping("")
    public String listUsers(Model model) {
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        return "admin/users/list";
    }


    //Tác dụng: Hiển thị danh sách chỉ BÁC SĨ
    @GetMapping("/doctors")
    public String listDoctors(Model model) {
        List<User> doctors = userService.getUsersByRole(Role.DOCTOR);
        model.addAttribute("users", doctors);
        model.addAttribute("userType", "Bác sĩ");
        return "admin/users/list";
    }
     // Tác dụng: Hiển thị danh sách chỉ BỆNH NHÂN
    @GetMapping("/patients")
    public String listPatients(Model model) {
        List<User> patients = userService.getUsersByRole(Role.PATIENT);
        model.addAttribute("users", patients);
        model.addAttribute("userType", "Bệnh nhân");
        return "admin/users/list";
    }


     // Tác dụng: Hiển thị form để tạo tài khoản bác sĩ mới
    @GetMapping("/create-doctor")
    public String showCreateDoctorForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("specialties", specialtyService.findAll());
        return "admin/users/create-doctor";
    }


     // Tác dụng: Xử lý tạo tài khoản bác sĩ mới - Với validation toàn bộ fields

    @PostMapping("/create-doctor")
    public String createDoctorAccount(@RequestParam(required = false) String username,
                                    @RequestParam(required = false) String password,
                                    @RequestParam(required = false) String fullName,
                                    @RequestParam(required = false) Long specialtyId,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        try {
            // Validation: Kiểm tra các field bắt buộc
            if (username == null || username.trim().isEmpty()) {
                throw new RuntimeException("Tên tài khoản không được để trống.");
            }
            if (password == null || password.trim().isEmpty()) {
                throw new RuntimeException("Mật khẩu không được để trống.");
            }
            if (fullName == null || fullName.trim().isEmpty()) {
                throw new RuntimeException("Họ và tên không được để trống.");
            }
            if (specialtyId == null) {
                throw new RuntimeException("Vui lòng chọn chuyên khoa.");
            }

            // Tạo tài khoản bác sĩ mới
            userService.createDoctorAccount(username, password, fullName, specialtyId);
            // Thành công, thêm thông báo và chuyển hướng sang trang danh sách bác sĩ
            redirectAttributes.addFlashAttribute("success", "Tạo tài khoản bác sĩ thành công!");
            return "redirect:/admin/users/doctors";
        } catch (RuntimeException e) {
            // Lỗi: quay lại form nhưng giữ dữ liệu đã nhập
            User user = new User();
            user.setUsername(username);
            user.setPassword(password);
            model.addAttribute("user", user);
            model.addAttribute("fullName", fullName);
            model.addAttribute("specialtyId", specialtyId);
            model.addAttribute("specialties", specialtyService.findAll());
            model.addAttribute("error", e.getMessage());
            return "admin/users/create-doctor";
        }
    }
     // Tác dụng: Khóa tài khoản (locked = true) → User không thể đăng nhập
    @PostMapping("/{userId}/lock")
    public String lockUser(@PathVariable Long userId, RedirectAttributes redirectAttributes) {
        try {
            userService.lockUser(userId);
            redirectAttributes.addFlashAttribute("success", "Khóa tài khoản thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }
    //  Tác dụng: Mở khóa tài khoản (locked = false) → User có thể đăng nhập trở lại
    @PostMapping("/{userId}/unlock")
    public String unlockUser(@PathVariable Long userId, RedirectAttributes redirectAttributes) {
        try {
            userService.unlockUser(userId);
            redirectAttributes.addFlashAttribute("success", "Mở khóa tài khoản thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }


     // Tác dụng: Vô hiệu hóa tài khoản (enabled = false) → User không thể sử dụng

    @PostMapping("/{userId}/disable")
    public String disableUser(@PathVariable Long userId, RedirectAttributes redirectAttributes) {
        try {
            userService.disableUser(userId);
            redirectAttributes.addFlashAttribute("success", "Vô hiệu hóa tài khoản thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }


     // Tác dụng: Kích hoạt tài khoản (enabled = true) → User có thể sử dụng

    @PostMapping("/{userId}/enable")
    public String enableUser(@PathVariable Long userId, RedirectAttributes redirectAttributes) {
        try {
            userService.enableUser(userId);
            redirectAttributes.addFlashAttribute("success", "Kích hoạt tài khoản thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }
     // Tác dụng: Xóa tài khoản người dùng vĩnh viễn
    @PostMapping("/{userId}/delete")
    public String deleteUser(@PathVariable Long userId, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(userId);
            redirectAttributes.addFlashAttribute("success", "Xóa tài khoản thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}