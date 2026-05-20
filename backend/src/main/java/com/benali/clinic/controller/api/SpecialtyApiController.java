package com.benali.clinic.controller.api;

import com.benali.clinic.model.Specialty;
import com.benali.clinic.service.SpecialtyService;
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
@RequestMapping("/api/specialties")
@RequiredArgsConstructor
public class SpecialtyApiController {
    private final SpecialtyService specialtyService;

    @GetMapping
    public List<Specialty> all() { return specialtyService.findAll(); }

    @GetMapping("/{id}")
    public Specialty one(@PathVariable("id") Long id) { return specialtyService.findById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Specialty create(@Valid @RequestBody Specialty specialty) { return specialtyService.create(specialty); }

    @PutMapping("/{id}")
    public Specialty update(@PathVariable("id") Long id, @Valid @RequestBody Specialty specialty) { return specialtyService.update(id, specialty); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) { specialtyService.delete(id); }
}
