package com.attraction.hospitalproject.controler;

import com.attraction.hospitalproject.repository.PatientRepository;
import com.attraction.hospitalproject.service.MedicalRecordService;
import com.attraction.hospitalproject.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/*
 * PatientHistoryController - Quản lý hồ sơ y tế của bệnh nhân
 * Tác dụng: Xem danh sách và chi tiết hồ sơ y tế (lịch khám đã hoàn thành + kết quả khám)
 * Endpoint prefix: /patient/history
 */
@Controller
@RequestMapping("/patient/history")
public class PatientHistoryController {
    private final MedicalRecordService medicalRecordService;
    private final UserService userService;
    private final PatientRepository patientRepository;

    public PatientHistoryController(MedicalRecordService medicalRecordService, UserService userService, PatientRepository patientRepository) {
        this.medicalRecordService = medicalRecordService;
        this.userService = userService;
        this.patientRepository = patientRepository;
    }


     // Tác dụng: Helper method - Thêm tên bệnh nhân vào Model

    private void addPatientName(Authentication authentication, Model model) {
        if (authentication != null) {
            var userOpt = userService.findByUsername(authentication.getName());
            if (userOpt.isPresent()) {
                var patientOpt = patientRepository.findByUser(userOpt.get());
                if (patientOpt.isPresent()) {
                    String fullName = patientOpt.get().getFullName();
                    if (fullName != null && !fullName.isBlank()) {
                        model.addAttribute("patientName", fullName);
                        return;
                    }
                }
            }
        }
        model.addAttribute("patientName", "Bệnh nhân");
    }


     // Tác dụng: Hiển thị danh sách hồ sơ y tế của bệnh nhân

    @GetMapping
    public String history(Authentication authentication, Model model) {
        var user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản."));
        model.addAttribute("records", medicalRecordService.getHistory(user));
        addPatientName(authentication, model);
        return "patient/history/list";
    }


     // Tác dụng: Hiển thị chi tiết một hồ sơ y tế

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Authentication authentication, Model model) {
        var user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản."));
        // Lấy danh sách hồ sơ và filter
        var record = medicalRecordService.getHistory(user).stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ y tế."));
        model.addAttribute("record", record);
        addPatientName(authentication, model);
        return "patient/history/detail";
    }
}
