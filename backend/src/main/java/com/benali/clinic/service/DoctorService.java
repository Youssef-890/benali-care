package com.benali.clinic.service;

import com.benali.clinic.exception.BusinessException;
import com.benali.clinic.exception.ResourceNotFoundException;
import com.benali.clinic.model.Doctor;
import com.benali.clinic.model.Specialty;
import com.benali.clinic.repository.AppointmentRepository;
import com.benali.clinic.repository.DoctorRepository;
import com.benali.clinic.util.PhoneNormalization;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DoctorService {
    private final DoctorRepository doctorRepository;
    private final SpecialtyService specialtyService;
    private final AppointmentRepository appointmentRepository;

    public List<Doctor> findAll() { return doctorRepository.findAll(); }

    public Doctor findById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + id));
    }

    public List<Doctor> findBySpecialty(Long specialtyId) { return doctorRepository.findBySpecialtyId(specialtyId); }

    public Doctor create(Doctor doctor) {
        Specialty specialty = specialtyService.findById(doctor.getSpecialty().getId());
        String phone = PhoneNormalization.normalize(doctor.getPhone());
        if (phone.isBlank()) {
            throw new BusinessException("Le téléphone est obligatoire.");
        }
        if (doctorRepository.existsByPhone(phone)) {
            throw new BusinessException("Ce numéro de téléphone est déjà enregistré pour un autre médecin.");
        }
        if (appointmentRepository.existsByPatientPhone(phone)) {
            throw new BusinessException(
                    "Ce numéro est déjà utilisé pour un patient (rendez-vous). Impossible de l’attribuer à un médecin.");
        }
        doctor.setPhone(phone);
        doctor.setSpecialty(specialty);
        return doctorRepository.save(doctor);
    }

    public Doctor update(Long id, Doctor request) {
        Doctor current = findById(id);
        Specialty specialty = specialtyService.findById(request.getSpecialty().getId());
        String phone = PhoneNormalization.normalize(request.getPhone());
        if (phone.isBlank()) {
            throw new BusinessException("Le téléphone est obligatoire.");
        }
        if (doctorRepository.existsByPhoneAndIdNot(phone, id)) {
            throw new BusinessException("Ce numéro de téléphone est déjà enregistré pour un autre médecin.");
        }
        if (appointmentRepository.existsByPatientPhone(phone)) {
            throw new BusinessException(
                    "Ce numéro est déjà utilisé pour un patient (rendez-vous). Impossible de l’attribuer à un médecin.");
        }
        current.setFirstName(request.getFirstName());
        current.setLastName(request.getLastName());
        current.setPhone(phone);
        current.setSpecialty(specialty);
        return doctorRepository.save(current);
    }

    public void delete(Long id) {
        if (appointmentRepository.existsByDoctorId(id)) {
            throw new BusinessException("Cannot delete doctor with appointments");
        }
        doctorRepository.delete(findById(id));
    }
}
