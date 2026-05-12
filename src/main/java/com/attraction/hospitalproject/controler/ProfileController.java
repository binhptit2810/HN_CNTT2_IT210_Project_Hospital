package com.attraction.hospitalproject.controler;

import com.attraction.hospitalproject.model.Doctor;
import com.attraction.hospitalproject.model.Patient;
import com.attraction.hospitalproject.model.Role;
import com.attraction.hospitalproject.model.User;
import com.attraction.hospitalproject.repository.DoctorRepository;
import com.attraction.hospitalproject.repository.PatientRepository;
import com.attraction.hospitalproject.repository.UserRepository;
import com.attraction.hospitalproject.service.SpecialtyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/*
 * ProfileController - Quản lý hồ sơ cá nhân
 * Tác dụng: Xem và cập nhật thông tin hồ sơ cho Admin, Bác sĩ, Bệnh nhân
 * Endpoint prefix: /profile
 */
@Controller
@RequestMapping("/profile")
public class ProfileController {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private SpecialtyService specialtyService;

    //Tác dụng: Hiển thị trang hồ sơ cá nhân

    @GetMapping
    public String showProfile(Authentication authentication, Model model) {
        // Lấy user hiện tại
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
        model.addAttribute("user", user);

        // Tùy theo role hiển thị view khác
        if (user.getRole() == Role.ADMIN) {
            return "profile/admin";
        }
        if (user.getRole() == Role.DOCTOR) {
            // Lấy Doctor entity, nếu không có thì tạo mới
            Doctor doctor = doctorRepository.findByUser(user)
                    .orElseGet(() -> doctorRepository.save(new Doctor("", "", user)));
            model.addAttribute("doctor", doctor);
            model.addAttribute("specialties", specialtyService.findAll());
            return "profile/doctor";
        }
        // Role PATIENT (mặc định)
        Patient patient = patientRepository.findByUser(user)
                .orElseGet(() -> patientRepository.save(new Patient("", "", "", user)));
        model.addAttribute("patient", patient);

        // Lấy tên bệnh nhân (nếu null thì dùng "Bệnh nhân")
        String patientName = (patient.getFullName() != null && !patient.getFullName().isBlank())
                ? patient.getFullName() : "Bệnh nhân";
        model.addAttribute("patientName", patientName);

        return "profile/patient";
    }


     // Tác dụng: Cập nhật thông tin hồ sơ bác sĩ
    @PostMapping("/doctor")
    public String updateDoctor(Authentication authentication,
                               @RequestParam String fullName,
                               @RequestParam Long specialtyId) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
        Doctor doctor = doctorRepository.findByUser(user)
                .orElseGet(() -> new Doctor("", "", user));
        doctor.setFullName(fullName);
        var specialty = specialtyService.getById(specialtyId);
        doctor.setSpecialtyEntity(specialty);
        doctor.setSpecialty(specialty.getName());
        doctorRepository.save(doctor);
        return "redirect:/profile?success";
    }
     // Tác dụng: Cập nhật thông tin hồ sơ bệnh nhân
    @PostMapping("/patient")
    public String updatePatient(Authentication authentication,
                                @RequestParam String fullName,
                                @RequestParam String phone,
                                @RequestParam String address) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
        Patient patient = patientRepository.findByUser(user)
                .orElseGet(() -> new Patient("", "", "", user));
        patient.setFullName(fullName);
        patient.setPhone(phone);
        patient.setAddress(address);
        patientRepository.save(patient);
        return "redirect:/profile?success";
    }
}
