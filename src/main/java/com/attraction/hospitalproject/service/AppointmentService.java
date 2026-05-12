package com.attraction.hospitalproject.service;

import com.attraction.hospitalproject.model.*;
import com.attraction.hospitalproject.repository.AppointmentRepository;
import com.attraction.hospitalproject.repository.DoctorRepository;
import com.attraction.hospitalproject.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/*
 * AppointmentService - Xử lý logic Business layer cho Appointment
 * Tác dụng: Tạo lịch khám, lấy danh sách lịch, hủy lịch, kiểm tra điều kiện hủy
 */
@Service
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              DoctorRepository doctorRepository,
                              PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    // Tác dụng: Tạo lịch khám mới

    public Appointment createAppointment(User user, Long doctorId, LocalDateTime scheduledAt, String note) {
        // Lấy bệnh nhân từ user, nếu không tìm thấy throw exception
        Patient patient = patientRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bệnh nhân."));
        // Lấy bác sĩ từ ID, nếu không tìm thấy throw exception
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bác sĩ."));

        // Kiểm tra scheduledAt không null
        if (scheduledAt == null) {
            throw new RuntimeException("Vui lòng chọn thời gian khám.");
        }
        // Kiểm tra thời gian phải ở tương lai
        if (scheduledAt.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Thời gian khám phải ở tương lai.");
        }
        // Kiểm tra bác sĩ không có lịch trùng
        if (appointmentRepository.existsByDoctorAndScheduledAt(doctor, scheduledAt)) {
            throw new RuntimeException("Bác sĩ đã có lịch vào thời gian này.");
        }

        // Tạo Appointment mới
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setScheduledAt(scheduledAt);
        appointment.setStatus(AppointmentStatus.CHO_KHAM); // Trạng thái chờ khám
        appointment.setNote(note == null ? "" : note.trim());

        // Lưu vào database
        return appointmentRepository.save(appointment);
    }

    //Tác dụng: Lấy danh sách lịch khám của bác sĩ theo status

    public List<Appointment> getDoctorAppointments(User user, AppointmentStatus status) {
        Doctor doctor = doctorRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bác sĩ."));
        // Lấy lịch khám ordered by scheduled time ascending
        return appointmentRepository.findByDoctorAndStatusOrderByScheduledAtAsc(doctor, status);
    }

    //Tác dụng: Lấy danh sách tất cả lịch khám của bệnh nhân (mọi status)

    public List<Appointment> getPatientAppointments(User user) {
        Patient patient = patientRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bệnh nhân."));
        // Lấy tất cả lịch, ordered by scheduled time descending (mới nhất trước)
        return appointmentRepository.findByPatientOrderByScheduledAtDesc(patient);
    }

    //Tác dụng: Lấy thông tin lịch khám từ ID

    public Appointment getById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch hẹn."));
    }

    // Tác dụng: Kiểm tra xem lịch khám có thể hủy được không

    public boolean canCancelAppointment(Appointment appointment) {
        // Nếu status không phải CHO_KHAM thì không hủy được
        if (appointment.getStatus() != AppointmentStatus.CHO_KHAM) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime appointmentTime = appointment.getScheduledAt();

        // Kiểm tra xem: (bây giờ + 24h) < thời gian khám?
        // Nếu true → còn > 24h → có thể hủy
        // Nếu false → còn <= 24h → không thể hủy
        return now.plusHours(24).isBefore(appointmentTime);
    }

    /*
      Tác dụng: Hủy lịch khám

     */
    public void cancelAppointment(User user, Long appointmentId) {
        // Lấy bệnh nhân, throw exception nếu không tìm
        Patient patient = patientRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bệnh nhân."));

        // Lấy lịch khám, throw exception nếu không tìm
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch hẹn."));

        // Kiểm tra bệnh nhân này có quyền hủy lịch không
        if (!appointment.getPatient().getId().equals(patient.getId())) {
            throw new RuntimeException("Bạn không có quyền hủy lịch này.");
        }

        // Kiểm tra lịch có status CHO_KHAM không
        if (appointment.getStatus() != AppointmentStatus.CHO_KHAM) {
            throw new RuntimeException("Chỉ có thể hủy lịch đang ở trạng thái chờ khám.");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime appointmentTime = appointment.getScheduledAt();

        // Kiểm tra có còn >= 24h không
        // Nếu: (bây giờ + 24h) >= thời gian khám → còn < 24h → lỗi
        if (now.plusHours(24).isAfter(appointmentTime)) {
            throw new RuntimeException("Chỉ có thể hủy lịch khi còn ít nhất 24 giờ trước thời gian khám.");
        }

        // Tất cả điều kiện đều thỏa → hủy lịch
        appointment.setStatus(AppointmentStatus.DA_HUY);
        appointmentRepository.save(appointment);
    }
}
