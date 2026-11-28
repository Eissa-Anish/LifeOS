package com.lifeos.service;

import com.lifeos.model.AppointmentStatus;
import com.lifeos.model.DoctorAppointment;
import com.lifeos.repository.DoctorAppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AppointmentService {

    private final DoctorAppointmentRepository appointmentRepository;

    public AppointmentService(DoctorAppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional(readOnly = true)
    public List<DoctorAppointment> getAllAppointments() {
        return appointmentRepository.findAllByOrderByAppointmentDateTimeAsc();
    }

    @Transactional(readOnly = true)
    public long countUpcomingScheduled() {
        return appointmentRepository.countByStatusAndAppointmentDateTimeAfter(
                AppointmentStatus.SCHEDULED, LocalDateTime.now());
    }

    public DoctorAppointment createAppointment(String doctorName, String specialty,
                                               LocalDateTime appointmentDateTime,
                                               String location, String notes) {
        if (doctorName == null || doctorName.trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor name must not be empty.");
        }
        if (appointmentDateTime == null) {
            throw new IllegalArgumentException("Appointment date and time are required.");
        }

        DoctorAppointment appt = new DoctorAppointment();
        appt.setDoctorName(doctorName.trim());
        appt.setSpecialty(specialty != null && !specialty.trim().isEmpty() ? specialty.trim() : null);
        appt.setAppointmentDateTime(appointmentDateTime);
        appt.setLocation(location != null && !location.trim().isEmpty() ? location.trim() : null);
        appt.setNotes(notes != null && !notes.trim().isEmpty() ? notes.trim() : null);
        appt.setStatus(AppointmentStatus.SCHEDULED);
        return appointmentRepository.save(appt);
    }

    public Optional<DoctorAppointment> updateStatus(Long id, AppointmentStatus status) {
        if (id == null || status == null) return Optional.empty();
        return appointmentRepository.findById(id).map(appt -> {
            appt.setStatus(status);
            return appointmentRepository.save(appt);
        });
    }

    public boolean deleteAppointment(Long id) {
        if (id == null || !appointmentRepository.existsById(id)) {
            return false;
        }
        appointmentRepository.deleteById(id);
        return true;
    }
}
