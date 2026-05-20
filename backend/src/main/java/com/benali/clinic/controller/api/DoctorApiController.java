package com.benali.clinic.controller.api;

import com.benali.clinic.model.Doctor;
import com.benali.clinic.service.DoctorService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class DoctorApiController {
    private final DoctorService doctorService;

    @GetMapping
    public List<Doctor> all() { return doctorService.findAll(); }

    @GetMapping("/{id}")
    public Doctor one(@PathVariable("id") Long id) { return doctorService.findById(id); }

    @GetMapping("/specialty/{id}")
    public List<Doctor> bySpecialty(@PathVariable("id") Long id) { return doctorService.findBySpecialty(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Doctor create(@Valid @RequestBody Doctor doctor) { return doctorService.create(doctor); }

    @PutMapping("/{id}")
    public Doctor update(@PathVariable("id") Long id, @Valid @RequestBody Doctor doctor) { return doctorService.update(id, doctor); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) { doctorService.delete(id); }
}
