package com.benali.clinic.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String phone;
    private SpecialtyDto specialty;
}
