package com.benali.clinic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * Corps JSON pour création de RDV (évite la désérialisation fragile de {@code Doctor} imbriqué).
 * La contrainte « pas dans le passé » est appliquée dans {@link com.benali.clinic.service.AppointmentService}
 * avec une petite marge horloge pour éviter les refus intempestifs.
 */
public record AppointmentCreateRequest(
        @NotBlank(message = "Le nom du patient est obligatoire.") String patientName,
        @NotBlank(message = "Le téléphone est obligatoire.") String patientPhone,
        @NotNull(message = "La date et l’heure sont obligatoires.") LocalDateTime appointmentDate,
        @NotNull(message = "Le médecin est obligatoire.") Long doctorId) {}
