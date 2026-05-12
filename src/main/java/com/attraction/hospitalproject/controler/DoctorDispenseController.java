package com.attraction.hospitalproject.controler;

import com.attraction.hospitalproject.service.DispenseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/*
 * DoctorDispenseController - Xem danh sách đơn thuốc chờ phát cho bác sĩ
 * Tác dụng: Hiển thị danh sách đơn thuốc (Prescription) chờ phát + chi tiết đơn
 * Endpoint prefix: /doctor/dispense/prescriptions
 */
@Controller
@RequestMapping("/doctor/dispense/prescriptions")
public class DoctorDispenseController {
    private final DispenseService dispenseService;

    public DoctorDispenseController(DispenseService dispenseService) {
        this.dispenseService = dispenseService;
    }

    // Tác dụng: Hiển thị danh sách đơn thuốc chờ phát

    @GetMapping
    public String list(Model model) {
        model.addAttribute("prescriptions", dispenseService.getPendingPrescriptions());
        return "doctor/dispense/list";
    }
     // Tác dụng: Hiển thị chi tiết một đơn thuốc
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("prescription", dispenseService.getById(id));
        return "doctor/dispense/detail";
    }

    // Tác dụng: Xác nhận phát thuốc (cập nhật status từ CHO_PHAT → DA_PHAT)
    @PostMapping("/{id}/confirm")
    public String confirm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            dispenseService.confirmDispense(id);
            redirectAttributes.addFlashAttribute("success", "Xác nhận cấp phát thành công!");
            return "redirect:/doctor/dispense/prescriptions";
        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("prescription", dispenseService.getById(id));
            return "doctor/dispense/detail";
        }
    }

    // Tác dụng: Từ chối phát đơn (cập nhật status từ CHO_PHAT → DA_TU_CHOI)
    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            dispenseService.rejectDispense(id);
            redirectAttributes.addFlashAttribute("success", "Đã từ chối cấp phát.");
            return "redirect:/doctor/dispense/prescriptions";
        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("prescription", dispenseService.getById(id));
            return "doctor/dispense/detail";
        }
    }
}
