package com.attraction.hospitalproject.service;

import com.attraction.hospitalproject.model.Doctor;
import com.attraction.hospitalproject.model.Patient;
import com.attraction.hospitalproject.model.Role;
import com.attraction.hospitalproject.model.User;
import com.attraction.hospitalproject.model.Specialty;
import com.attraction.hospitalproject.repository.AppointmentRepository;
import com.attraction.hospitalproject.repository.DoctorRepository;
import com.attraction.hospitalproject.repository.PatientRepository;
import com.attraction.hospitalproject.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/*
 * UserService - Xử lý logic Business layer cho User
 * Tác dụng: Đăng ký, đăng nhập, quản lý tài khoản (khóa, xóa, enable/disable)
 */
@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private SpecialtyService specialtyService;
    @Autowired
    private AppointmentRepository appointmentRepository;


     //Tác dụng: Đăng ký tài khoản mới (Bệnh nhân hoặc Bác sĩ)
    public User register(String username, String password, Role role,
                         String fullName, String phone, String address, String specialty) {
        // Kiểm tra username không trùng
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("username đã tồn tại ");
        }
        // Nếu role null thì mặc định PATIENT
        Role safeRole = role == null ? Role.PATIENT : role;
        // Không cho đăng ký ADMIN qua API
        if (safeRole == Role.ADMIN) {
            throw new IllegalArgumentException("Không thể tự đăng ký Admin");
        }

        // Tạo User mới
        User user = new User();
        user.setUsername(username);
        // Mã hóa password trước khi lưu
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(safeRole);
        User savedUser = userRepository.save(user);

        // Lấy displayName: nếu fullName null/trống thì dùng username
        String displayName = (fullName == null || fullName.isBlank()) ? username : fullName.trim();

        // Tạo Doctor hoặc Patient entity tương ứng
        if (safeRole == Role.DOCTOR) {
            Doctor doctor = new Doctor();
            doctor.setFullName(displayName);
            doctor.setSpecialty(specialty == null ? "" : specialty.trim());
            doctor.setUser(savedUser);
            doctorRepository.save(doctor);
        } else if (safeRole == Role.PATIENT) {
            Patient patient = new Patient();
            patient.setFullName(displayName);
            patient.setPhone(phone == null ? "" : phone.trim());
            patient.setAddress(address == null ? "" : address.trim());
            patient.setUser(savedUser);
            patientRepository.save(patient);
        }
        return savedUser;
    }


     // Tác dụng: Tìm User từ username

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }


     // Tác dụng: Kiểm tra đăng nhập (username + password)

    public boolean login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("không tìm thấy user"));

        // Sử dụng passwordEncoder để so sánh (vì password được mã hóa)
        return passwordEncoder.matches(password, user.getPassword());
    }


     // Tác dụng: Admin tạo tài khoản bác sĩ mới

    public User createDoctorAccount(String username, String password, String fullName, Long specialtyId) {
        // Kiểm tra username không trùng
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Tên tài khoản đã tồn tại");
        }

        // Lấy specialty, nếu không tìm thấy throw exception
        Specialty specialty = specialtyService.getById(specialtyId);

        // Tạo User mới
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(Role.DOCTOR);
        user.setEnabled(true);
        user.setLocked(false);

        User savedUser = userRepository.save(user);

        // Tạo Doctor entity
        Doctor doctor = new Doctor();
        doctor.setFullName(fullName);
        doctor.setSpecialtyEntity(specialty);
        doctor.setSpecialty(specialty.getName());
        doctor.setUser(savedUser);
        doctorRepository.save(doctor);

        return savedUser;
    }


     // Tác dụng: Lấy danh sách tất cả users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }


     // Tác dụng: Lấy danh sách users theo role

    public List<User> getUsersByRole(Role role) {
        return userRepository.findAll().stream()
                .filter(user -> user.getRole() == role)
                .toList();
    }

    // Tác dụng: Khóa tài khoản (locked = true)

    public void lockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        user.setLocked(true);
        userRepository.save(user);
    }

    // Tác dụng: Mở khóa tài khoản (locked = false)
    public void unlockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        user.setLocked(false);
        userRepository.save(user);
    }

    // Tác dụng: Kích hoạt tài khoản (enabled = true)
    public void enableUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        user.setEnabled(true);
        userRepository.save(user);
    }

    // Tác dụng: Vô hiệu hóa tài khoản (enabled = false)

    public void disableUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        user.setEnabled(false);
        userRepository.save(user);
    }

    //Tác dụng: Xóa user vĩnh viễn

    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        
        // Không thể xóa ADMIN
        if (user.getRole() == Role.ADMIN) {
            throw new RuntimeException("Không thể xóa tài khoản admin");
        }
        
        // Xóa Doctor hoặc Patient entity trước (để maintain referential integrity)
        if (user.getDoctor() != null) {
            Doctor doctor = user.getDoctor();

            // Kiểm tra xem bác sĩ có lịch khám không
            long appointmentCount = appointmentRepository.findByDoctor(doctor).size();
            if (appointmentCount > 0) {
                throw new RuntimeException("Bác sĩ đang có lịch khám, không thể xóa");
            }


            doctorRepository.delete(doctor);
        } else if (user.getPatient() != null) {
            patientRepository.delete(user.getPatient());
        }
        
        // Sau đó xóa User
        userRepository.delete(user);
    }
}
