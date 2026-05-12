package com.attraction.hospitalproject.controler;

import com.attraction.hospitalproject.model.Appointment;
import com.attraction.hospitalproject.model.Specialty;
import com.attraction.hospitalproject.service.AppointmentService;
import com.attraction.hospitalproject.repository.DoctorRepository;
import com.attraction.hospitalproject.repository.PatientRepository;
import com.attraction.hospitalproject.service.SpecialtyService;
import com.attraction.hospitalproject.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/*
 * PatientAppointmentController - Quản lý lịch khám cho bệnh nhân
 * Tác dụng: Đặt lịch khám mới, xem danh sách lịch, hủy lịch
 * Endpoint prefix: /patient/appointments
 */
@Controller
@RequestMapping("/patient/appointments")
public class PatientAppointmentController {
    private final AppointmentService appointmentService;
    private final SpecialtyService specialtyService;
    private final DoctorRepository doctorRepository;
    private final UserService userService;
    private final PatientRepository patientRepository;

    public PatientAppointmentController(AppointmentService appointmentService,
                                        SpecialtyService specialtyService,
                                        DoctorRepository doctorRepository,
                                        UserService userService,
                                        PatientRepository patientRepository) {
        this.appointmentService = appointmentService;
        this.specialtyService = specialtyService;
        this.doctorRepository = doctorRepository;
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


     // Tác dụng: Hiển thị danh sách tất cả lịch khám của bệnh nhân
    @GetMapping
    public String list(Authentication authentication, Model model) {
        // Lấy user hiện tại, nếu không tìm thấy thì throw exception
        var user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản."));

        // Lấy danh sách lịch hẹn của bệnh nhân
        var appointments = appointmentService.getPatientAppointments(user);
                            appointments = appointments.stream()
                           .sorted(Comparator.comparing(Appointment::getScheduledAt) )
                            .collect(Collectors.toList());
        // Tạo map để kiểm tra xem lịch nào có thể hủy được
        Map<Long, Boolean> canCancelMap = new HashMap<>();
        for (var appointment : appointments) {
            canCancelMap.put(appointment.getId(), appointmentService.canCancelAppointment(appointment));
        }

        model.addAttribute("appointments", appointments);
        model.addAttribute("canCancelMap", canCancelMap);
        addPatientName(authentication, model);
        return "patient/appointments/list";
    }
     // Tác dụng: Hiển thị form đặt lịch khám mới
    @GetMapping("/new")
    public String createForm(Authentication authentication, @RequestParam(required = false) Long specialtyId, Model model) {
        // Lấy danh sách tất cả chuyên khoa
        List<Specialty> specialties = specialtyService.findAll();
        model.addAttribute("specialties", specialties);
        model.addAttribute("selectedSpecialtyId", specialtyId);

        // Nếu specialtyId được truyền, thì chỉ hiện bác sĩ của chuyên khoa đó
        if (specialtyId != null) {
            model.addAttribute("doctors", doctorRepository.findBySpecialtyEntityId(specialtyId));
        } else {
            // Nếu không thì hiện tất cả bác sĩ
            model.addAttribute("doctors", doctorRepository.findAll());
        }
        addPatientName(authentication, model);
        return "patient/appointments/form";
    }


     //Tác dụng: Xử lý đặt lịch khám

    @PostMapping
    public String create(Authentication authentication,
                         @RequestParam(required = false) Long doctorId,
                         @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime scheduledAt,
                         @RequestParam(required = false) String note,
                         Model model) {
        try {
            // Kiểm tra doctorId không được null
            if (doctorId == null) {
                throw new RuntimeException("Vui lòng chọn bác sĩ.");
            }
            // Kiểm tra scheduledAt không được null
            if (scheduledAt == null) {
                throw new RuntimeException("Vui lòng chọn ngày giờ khám.");
            }
            // Lấy user hiện tại
            var user = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản."));
            // Tạo lịch khám
            appointmentService.createAppointment(user, doctorId, scheduledAt, note);
            // Thành công, redirect sang danh sách lịch
            return "redirect:/patient/appointments";
        } catch (RuntimeException ex) {
            // Lỗi: quay lại form nhưng giữ dữ liệu đã nhập
            // Tạo appointment object để preserve form data
            com.attraction.hospitalproject.model.Appointment appointment = new com.attraction.hospitalproject.model.Appointment();
            if (doctorId != null) {
                doctorRepository.findById(doctorId).ifPresent(appointment::setDoctor);
            }
            appointment.setScheduledAt(scheduledAt);
            appointment.setNote(note);

            model.addAttribute("appointment", appointment);
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("specialties", specialtyService.findAll());
            model.addAttribute("doctors", doctorRepository.findAll());
            addPatientName(authentication, model);
            return "patient/appointments/form";
        }
    }

    // Tác dụng: Hủy lịch khám
    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            // Lấy user hiện tại
            var user = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản."));
            // Gọi service để hủy lịch
            appointmentService.cancelAppointment(user, id);
            // Thành công, thêm thông báo success
            redirectAttributes.addFlashAttribute("success", "Lịch khám đã được hủy thành công!");
            return "redirect:/patient";
        } catch (RuntimeException ex) {
            // Lỗi: thêm thông báo error
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/patient";
        }
    }
}
