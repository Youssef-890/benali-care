package com.benali.clinic.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AppointmentDto {
    private Long id;
    private String patientName;
    private String patientPhone;
    private LocalDateTime appointmentDate;
    private String status;
    private DoctorDto doctor;
}
