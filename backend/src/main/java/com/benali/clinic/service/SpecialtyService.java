package com.benali.clinic.service;

import com.benali.clinic.exception.BusinessException;
import com.benali.clinic.exception.ResourceNotFoundException;
import com.benali.clinic.model.Specialty;
import com.benali.clinic.repository.DoctorRepository;
import com.benali.clinic.repository.SpecialtyRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SpecialtyService {
    private final SpecialtyRepository specialtyRepository;
    private final DoctorRepository doctorRepository;

    public List<Specialty> findAll() { return specialtyRepository.findAll(); }

    public Specialty findById(Long id) {
        return specialtyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Specialty not found: " + id));
    }

    public Specialty create(Specialty specialty) {
        if (specialtyRepository.existsByNameIgnoreCase(specialty.getName())) {
            throw new BusinessException("Specialty name already exists");
        }
        return specialtyRepository.save(specialty);
    }

    public Specialty update(Long id, Specialty req) {
        Specialty current = findById(id);
        current.setName(req.getName());
        return specialtyRepository.save(current);
    }

    public void delete(Long id) {
        if (!doctorRepository.findBySpecialtyId(id).isEmpty()) {
            throw new BusinessException("Cannot delete specialty with doctors");
        }
        specialtyRepository.delete(findById(id));
    }
}
