package com.benali.clinic.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Corps JSON pour POST /api/appointments (aligné sur {@code AppointmentCreateRequest} côté backend).
 */
@Data
public class AppointmentCreatePayload {
    private String patientName;
    private String patientPhone;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime appointmentDate;

    private Long doctorId;
}
