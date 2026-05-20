package com.benali.clinic.service;

import com.benali.clinic.dto.AppointmentStatusUpdateRequest;
import com.benali.clinic.exception.BusinessException;
import com.benali.clinic.exception.ResourceNotFoundException;
import com.benali.clinic.model.Appointment;
import com.benali.clinic.model.AppointmentStatus;
import com.benali.clinic.repository.AppointmentRepository;
import com.benali.clinic.repository.DoctorRepository;
import com.benali.clinic.util.PhoneNormalization;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorService doctorService;

    public List<Appointment> findAll() { return appointmentRepository.findAll(); }

    public Appointment findById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + id));
    }

    public List<Appointment> byDoctor(Long doctorId) { return appointmentRepository.findByDoctorId(doctorId); }

    public List<Appointment> byDate(LocalDate date) { return appointmentRepository.findByDay(date); }

    public List<Appointment> byStatus(AppointmentStatus status) { return appointmentRepository.findByStatus(status); }

    public List<Appointment> search(String name) { return appointmentRepository.searchByPatientName(name); }

    public Appointment create(Appointment appointment) {
        if (appointment.getDoctor() == null || appointment.getDoctor().getId() == null) {
            throw new BusinessException("Le médecin est obligatoire.");
        }
        String patientPhone = PhoneNormalization.normalize(appointment.getPatientPhone());
        if (patientPhone.isBlank()) {
            throw new BusinessException("Le téléphone est obligatoire.");
        }
        if (doctorRepository.existsByPhone(patientPhone)) {
            throw new BusinessException(
                    "Ce numéro correspond à celui d'un médecin. Saisissez le numéro du patient.");
        }
        appointment.setPatientPhone(patientPhone);
        LocalDateTime now = LocalDateTime.now();
        // Petite marge : évite un refus si l'horloge client/serveur diffère de quelques secondes.
        if (appointment.getAppointmentDate().isBefore(now.minusMinutes(2))) {
            throw new BusinessException("La date du rendez-vous ne peut pas être dans le passé.");
        }
        Long doctorId = appointment.getDoctor().getId();
        if (appointmentRepository.existsByDoctorIdAndAppointmentDate(doctorId, appointment.getAppointmentDate())) {
            throw new BusinessException("Ce créneau est déjà réservé pour ce médecin.");
        }
        appointment.setDoctor(doctorService.findById(doctorId));
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        return appointmentRepository.save(appointment);
    }

    public Appointment update(Long id, Appointment request) {
        Appointment current = findById(id);
        if (current.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new BusinessException("Cannot modify DONE or CANCELLED appointment");
        }
        if (request.getDoctor() == null || request.getDoctor().getId() == null) {
            throw new BusinessException("Le médecin est obligatoire.");
        }
        if (request.getAppointmentDate().isBefore(LocalDateTime.now())) {
            throw new BusinessException("La date du rendez-vous ne peut pas être dans le passé.");
        }
        Long doctorId = request.getDoctor().getId();
        if (!doctorId.equals(current.getDoctor().getId())
                || !request.getAppointmentDate().equals(current.getAppointmentDate())) {
            if (appointmentRepository.existsByDoctorIdAndAppointmentDate(doctorId, request.getAppointmentDate())) {
                throw new BusinessException("Ce créneau est déjà réservé pour ce médecin.");
            }
        }
        String patientPhone = PhoneNormalization.normalize(request.getPatientPhone());
        if (patientPhone.isBlank()) {
            throw new BusinessException("Le téléphone est obligatoire.");
        }
        if (doctorRepository.existsByPhone(patientPhone)) {
            throw new BusinessException(
                    "Ce numéro correspond à celui d'un médecin. Saisissez le numéro du patient.");
        }
        current.setPatientName(request.getPatientName());
        current.setPatientPhone(patientPhone);
        current.setAppointmentDate(request.getAppointmentDate());
        current.setDoctor(doctorService.findById(doctorId));
        return appointmentRepository.save(current);
    }

    public Appointment updateStatus(Long id, AppointmentStatusUpdateRequest request) {
        Appointment current = findById(id);
        if (current.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new BusinessException("Status already final and cannot be changed");
        }
        if (request.getStatus() == AppointmentStatus.SCHEDULED) {
            throw new BusinessException("Cannot revert status to SCHEDULED");
        }
        current.setStatus(request.getStatus());
        return appointmentRepository.save(current);
    }

    public void delete(Long id) {
        appointmentRepository.delete(findById(id));
    }
}
