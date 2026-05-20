package com.benali.clinic.repository;

import com.benali.clinic.model.Appointment;
import com.benali.clinic.model.AppointmentStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDoctorId(Long doctorId);

    List<Appointment> findByStatus(AppointmentStatus status);

    @Query("select a from Appointment a where lower(a.patientName) like lower(concat('%', :name, '%'))")
    List<Appointment> searchByPatientName(@Param("name") String name);

    boolean existsByDoctorId(Long doctorId);

    boolean existsByDoctorIdAndAppointmentDate(Long doctorId, LocalDateTime appointmentDate);

    boolean existsByPatientPhone(String patientPhone);

    @Query("select a from Appointment a where a.appointmentDate >= :start and a.appointmentDate < :end")
    List<Appointment> findByDate(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    default List<Appointment> findByDay(LocalDate date) {
        return findByDate(date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }
}
