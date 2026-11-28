package com.lifeos.repository;

import com.lifeos.model.AppointmentStatus;
import com.lifeos.model.DoctorAppointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface DoctorAppointmentRepository extends JpaRepository<DoctorAppointment, Long> {
    List<DoctorAppointment> findAllByOrderByAppointmentDateTimeAsc();
    long countByStatusAndAppointmentDateTimeAfter(AppointmentStatus status, LocalDateTime after);
}
