package com.attraction.hospitalproject.controler;

import com.attraction.hospitalproject.service.DispenseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/dispense/prescriptions")
public class DispenseController {
    private final DispenseService dispenseService;

    public DispenseController(DispenseService dispenseService) {
        this.dispenseService = dispenseService;
    }


     // Tác dụng: Hiển thị danh sách đơn thuốc chờ phát
    @GetMapping
    public String list(Model model) {
        model.addAttribute("prescriptions", dispenseService.getPendingPrescriptions());
        return "dispense/list";
    }
     // Tác dụng: Hiển thị chi tiết một đơn thuốc
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("prescription", dispenseService.getById(id));
        return "dispense/detail";
    }
     // Tác dụng: Hiển thị lịch sử đơn thuốc đã phát
    @GetMapping("/history")
    public String history(Model model) {
        model.addAttribute("prescriptions", dispenseService.getHistoryPrescriptions());
        return "dispense/history";
    }
     // Tác dụng: Xác nhận phát thuốc (cập nhật status từ CHO_PHAT → DA_PHAT)
    @PostMapping("/{id}/confirm")
    public String confirm(@PathVariable Long id, Model model) {
        try {
            dispenseService.confirmDispense(id);
            return "redirect:/dispense/prescriptions?success";
        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("prescription", dispenseService.getById(id));
            return "dispense/detail";
        }
    }
     // Tác dụng: Từ chối phát đơn (cập nhật status từ CHO_PHAT → DA_TU_CHOI hoặc tương tự)
    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id, Model model) {
        try {
            dispenseService.rejectDispense(id);
            return "redirect:/dispense/prescriptions/history?rejected";
        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("prescription", dispenseService.getById(id));
            return "dispense/detail";
        }
    }
}
