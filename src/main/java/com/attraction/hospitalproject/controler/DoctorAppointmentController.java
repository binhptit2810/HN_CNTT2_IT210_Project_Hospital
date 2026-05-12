package com.attraction.hospitalproject.controler;

import com.attraction.hospitalproject.model.AppointmentStatus;
import com.attraction.hospitalproject.service.AppointmentService;
import com.attraction.hospitalproject.service.MedicineService;
import com.attraction.hospitalproject.service.UserService;
import com.attraction.hospitalproject.service.VisitService;
import com.attraction.hospitalproject.repository.DoctorRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/*
 * DoctorAppointmentController - Quản lý lịch khám cho bác sĩ
 * Tác dụng: Xem lịch khám chờ, ghi lại kết quả khám, kê đơn thuốc
 * Endpoint prefix: /doctor/appointments
 */
@Controller
@RequestMapping("/doctor/appointments")
public class DoctorAppointmentController {
    private final AppointmentService appointmentService;
    private final VisitService visitService;
    private final MedicineService medicineService;
    private final UserService userService;
    private final DoctorRepository doctorRepository;

    public DoctorAppointmentController(AppointmentService appointmentService,
                                       VisitService visitService,
                                       MedicineService medicineService,
                                       UserService userService,
                                       DoctorRepository doctorRepository) {
        this.appointmentService = appointmentService;
        this.visitService = visitService;
        this.medicineService = medicineService;
        this.userService = userService;
        this.doctorRepository = doctorRepository;
    }


     // Tác dụng: Hiển thị danh sách lịch khám CHỜ KHÁM của bác sĩ
    @GetMapping
    public String list(Authentication authentication, Model model) {
        // Lấy user (bác sĩ) hiện tại
        var user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản."));
        // Lấy danh sách lịch khám chờ (status = CHO_KHAM)
        model.addAttribute("appointments", appointmentService.getDoctorAppointments(user, AppointmentStatus.CHO_KHAM));
        model.addAttribute("doctorName", resolveDoctorName(user));
        return "doctor/appointments/list";
    }


     // Tác dụng: Hiển thị form ghi lại kết quả khám cho một lịch khám
    @GetMapping("/{id}")
    public String visitForm(@PathVariable Long id, Authentication authentication, Model model) {
        var user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản."));
        // Lấy thông tin lịch khám
        model.addAttribute("appointment", appointmentService.getById(id));
        // Lấy danh sách thuốc
        model.addAttribute("medicines", medicineService.findAll());
        model.addAttribute("doctorName", resolveDoctorName(user));
        return "doctor/appointments/visit";
    }


     // Tác dụng: Xử lý ghi lại kết quả khám, diagnosis, kê đơn thuốc
    @PostMapping("/{id}/visit")
    public String submitVisit(@PathVariable Long id,
                              @RequestParam(required = false) String diagnosis,
                              @RequestParam(required = false) String notes,
                              @RequestParam(required = false) List<Long> medicineId,
                              @RequestParam(required = false) List<Integer> quantity,
                              @RequestParam(required = false) List<String> usageInstruction,
                              Authentication authentication,
                              Model model) {
        var user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản."));
        try {
            // Xử lý các list tham số (nếu null thì đặt thành empty list)
            List<Long> medicineIds = medicineId == null ? new ArrayList<>() : medicineId;
            List<Integer> quantities = quantity == null ? new ArrayList<>() : quantity;
            List<String> instructions = usageInstruction == null ? new ArrayList<>() : usageInstruction;

            // Ghi lại kết quả khám (Visit), tạo đơn thuốc, cập nhật status lịch
            visitService.recordVisit(user, id, diagnosis, notes, medicineIds, quantities, instructions);

            // Thành công, redirect sang danh sách lịch
            return "redirect:/doctor/appointments";
        } catch (RuntimeException ex) {
            // Lỗi: quay lại form visit
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("appointment", appointmentService.getById(id));
            model.addAttribute("medicines", medicineService.findAll());
            model.addAttribute("doctorName", resolveDoctorName(user));
            return "doctor/appointments/visit";
        }
    }
     // Tác dụng: Helper method - Lấy tên bác sĩ từ User object

    private String resolveDoctorName(com.attraction.hospitalproject.model.User user) {
        return doctorRepository.findByUser(user)
                .map(doctor -> doctor.getFullName() == null || doctor.getFullName().isBlank()
                        ? "Bác sĩ"
                        : doctor.getFullName())
                .orElse("Bác sĩ");
    }
}
