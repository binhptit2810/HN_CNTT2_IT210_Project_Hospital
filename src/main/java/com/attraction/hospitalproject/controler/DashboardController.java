package com.attraction.hospitalproject.controler;

import com.attraction.hospitalproject.repository.DoctorRepository;
import com.attraction.hospitalproject.repository.PatientRepository;
import com.attraction.hospitalproject.repository.MedicineRepository;
import com.attraction.hospitalproject.repository.AppointmentRepository;
import com.attraction.hospitalproject.model.Role;
import com.attraction.hospitalproject.service.UserService;
import com.attraction.hospitalproject.service.DispenseService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/*
  DashboardController - Điều khiển hiển thị trang dashboard cho 3 vai trò (Admin, Doctor, Patient)
  Tác dụng: Xử lý các request GET để hiển thị trang dashboard phù hợp với vai trò của người dùng
 */
@Controller
public class DashboardController {
    private final UserService userService;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final MedicineRepository medicineRepository;
    private final AppointmentRepository appointmentRepository;
    private final DispenseService dispenseService;


    // Constructor - Khởi tạo các dependency services
    public DashboardController(UserService userService, DoctorRepository doctorRepository,
                              PatientRepository patientRepository, MedicineRepository medicineRepository,
                              AppointmentRepository appointmentRepository, DispenseService dispenseService) {
        this.userService = userService;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.medicineRepository = medicineRepository;
        this.appointmentRepository = appointmentRepository;
        this.dispenseService = dispenseService;
    }

    // Tác dụng: Hiển thị trang dashboard cho Admin với thống kê
    @GetMapping("/admin")
    public String adminPage(Model model) {
        // Lấy thống kê hệ thống
        // 1. Tổng số thuốc
        long totalMedicines = medicineRepository.count();

        // 2. Tổng số tài khoản bệnh nhân
        long totalPatients = userService.getUsersByRole(Role.PATIENT).size();

        // 3. Tổng số lịch khám
        long totalAppointments = appointmentRepository.count();

        // số đơn thuốc đã phát
        long dispensedPrescriptions = dispenseService.getHistoryPrescriptions().size();

        // Thêm thống kê vào Model
        model.addAttribute("totalMedicines", totalMedicines);
        model.addAttribute("totalPatients", totalPatients);
        model.addAttribute("totalAppointments", totalAppointments);
        model.addAttribute("dispensedPrescriptions", dispensedPrescriptions);


        return "dashboard/admin";
    }

    // Tác dụng: Hiển thị trang dashboard cho Bác sĩ với thông tin họ tên
    @GetMapping("/doctor")
    public String doctorPage(Authentication authentication, Model model) {
        String doctorName = "Bác sĩ";
        // Kiểm tra xem user đã đăng nhập hay chưa
        if (authentication != null) {
            // Lấy user info từ username của Authentication
            var userOpt = userService.findByUsername(authentication.getName());
            if (userOpt.isPresent()) {
                // Tìm Doctor entity tương ứng với User
                var doctorOpt = doctorRepository.findByUser(userOpt.get());
                if (doctorOpt.isPresent()) {
                    // Lấy họ tên của bác sĩ
                    String fullName = doctorOpt.get().getFullName();
                    // Nếu họ tên không null và không trống thì cập nhật
                    if (fullName != null && !fullName.isBlank()) {
                        doctorName = fullName;
                    }
                }
            }
        }
        // Thêm tên bác sĩ vào Model để template có thể sử dụng
        model.addAttribute("doctorName", doctorName);

        // Thêm danh sách đơn thuốc chờ phát
        model.addAttribute("pendingPrescriptions", dispenseService.getPendingPrescriptions());

        return "dashboard/doctor";
    }


     // Tác dụng: Hiển thị trang dashboard cho Bệnh nhân (welcome page)
     // Lịch hẹn sẽ được hiển thị ở trang riêng: /patient/appointments
     @GetMapping("/patient")
     public String patientPage(Authentication authentication, Model model) {
         String patientName = "Bệnh nhân"; // Mặc định
         // Kiểm tra xem user đã đăng nhập hay chưa
         if (authentication != null) {
             // Lấy user info từ username
             var userOpt = userService.findByUsername(authentication.getName());
             if (userOpt.isPresent()) {
                 // Tìm Patient entity tương ứng với User
                 var patientOpt = patientRepository.findByUser(userOpt.get());
                 if (patientOpt.isPresent()) {
                     // Lấy họ tên của bệnh nhân
                     String fullName = patientOpt.get().getFullName();
                     // Nếu họ tên không null và không trống thì cập nhật
                     if (fullName != null && !fullName.isBlank()) {
                         patientName = fullName;
                     }
                 }
             }
         }
         // Thêm tên bệnh nhân vào Model
         model.addAttribute("patientName", patientName);
         return "dashboard/patient";
     }
}
