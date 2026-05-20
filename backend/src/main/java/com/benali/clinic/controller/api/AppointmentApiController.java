package com.benali.clinic.controller.api;

import com.benali.clinic.dto.AppointmentCreateRequest;
import com.benali.clinic.dto.AppointmentStatusUpdateRequest;
import com.benali.clinic.model.Appointment;
import com.benali.clinic.model.AppointmentStatus;
import com.benali.clinic.model.Doctor;
import com.benali.clinic.service.AppointmentService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentApiController {
    private final AppointmentService appointmentService;

    @GetMapping
    public List<Appointment> all() { return appointmentService.findAll(); }

    @GetMapping("/{id}")
    public Appointment one(@PathVariable("id") Long id) { return appointmentService.findById(id); }

    @GetMapping("/doctor/{id}")
    public List<Appointment> byDoctor(@PathVariable("id") Long id) { return appointmentService.byDoctor(id); }

    @GetMapping("/date")
    public List<Appointment> byDate(@RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return appointmentService.byDate(date);
    }

    @GetMapping("/status/{status}")
    public List<Appointment> byStatus(@PathVariable("status") AppointmentStatus status) { return appointmentService.byStatus(status); }

    @GetMapping("/search")
    public List<Appointment> search(@RequestParam("name") String name) { return appointmentService.search(name); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@Valid @RequestBody AppointmentCreateRequest request) {
        Appointment appointment = Appointment.builder()
                .patientName(request.patientName())
                .patientPhone(request.patientPhone())
                .appointmentDate(request.appointmentDate())
                .doctor(Doctor.builder().id(request.doctorId()).build())
                .build();
        appointmentService.create(appointment);
    }

    @PutMapping("/{id}")
    public Appointment update(@PathVariable("id") Long id, @Valid @RequestBody Appointment appointment) {
        return appointmentService.update(id, appointment);
    }

    @PutMapping("/{id}/status")
    public Appointment updateStatus(@PathVariable("id") Long id, @Valid @RequestBody AppointmentStatusUpdateRequest request) {
        return appointmentService.updateStatus(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) { appointmentService.delete(id); }
}
