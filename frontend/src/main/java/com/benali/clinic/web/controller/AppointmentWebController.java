package com.benali.clinic.web.controller;

import com.benali.clinic.web.dto.AppointmentCreatePayload;
import com.benali.clinic.web.dto.AppointmentDto;
import com.benali.clinic.web.dto.DoctorDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/appointments")
public class AppointmentWebController {

    /** Message affiché après création (stocké en session le temps de la redirection). */
    private static final String SESSION_RDV_CREATED_MSG = "benali.session.rdvCreatedMessage";

    private static final DateTimeFormatter DATETIME_LOCAL = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public AppointmentWebController(RestClient apiClient, ObjectMapper objectMapper) {
        this.restClient = apiClient;
        this.objectMapper = objectMapper;
    }

    @GetMapping
    public String list(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "date", required = false) String date,
            HttpServletRequest request,
            Model model) {
        consumeSessionRdvCreatedMessage(request, model);

        List<AppointmentDto> appointments = List.of();
        try {
            if (name != null && !name.isBlank()) {
                appointments = restClient.get()
                        .uri(uriBuilder -> uriBuilder.path("/appointments/search").queryParam("name", name).build())
                        .retrieve().body(new ParameterizedTypeReference<>() {});
            } else if (status != null && !status.isBlank()) {
                appointments = restClient.get().uri("/appointments/status/{status}", status).retrieve()
                        .body(new ParameterizedTypeReference<>() {});
            } else if (date != null && !date.isBlank()) {
                appointments = restClient.get()
                        .uri(uriBuilder -> uriBuilder.path("/appointments/date").queryParam("date", date).build())
                        .retrieve().body(new ParameterizedTypeReference<>() {});
            } else {
                appointments = restClient.get().uri("/appointments").retrieve().body(new ParameterizedTypeReference<>() {});
            }
            model.addAttribute("appointments", appointments == null ? List.of() : appointments);
        } catch (RestClientException ex) {
            model.addAttribute("appointments", List.of());
            model.addAttribute(
                    "errorMessage",
                    "Impossible de charger les rendez-vous. Démarrez le backend et vérifiez benali.api.base-url "
                            + "(ex. http://localhost:8083/api).");
        }
        model.addAttribute("filterName", name == null ? "" : name);
        model.addAttribute("filterStatus", status == null ? "" : status);
        model.addAttribute("filterDate", date == null ? "" : date);
        return "appointments/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        List<DoctorDto> doctors = List.of();
        try {
            List<DoctorDto> fetched =
                    restClient.get().uri("/doctors").retrieve().body(new ParameterizedTypeReference<>() {});
            if (fetched != null) {
                doctors = fetched;
            }
        } catch (RestClientException ignored) {
            model.addAttribute(
                    "errorMessage",
                    "Impossible de charger la liste des médecins. Vérifiez que le backend est démarré.");
        }
        model.addAttribute("doctors", doctors);
        return "appointments/add";
    }

    @PostMapping("/add")
    public String add(
            @RequestParam("patientName") String patientName,
            @RequestParam("patientPhone") String patientPhone,
            @RequestParam("appointmentDate") String appointmentDateRaw,
            @RequestParam(value = "doctorId", required = false) Long doctorId,
            Model model,
            HttpServletRequest request) {
        LocalDateTime appointmentDate;
        try {
            if (appointmentDateRaw == null || appointmentDateRaw.isBlank()) {
                return addFormWithError(model, patientName, patientPhone, doctorId, null,
                        "La date et l’heure sont obligatoires.");
            }
            appointmentDate = parseAppointmentDateTime(appointmentDateRaw.trim());
        } catch (DateTimeParseException e) {
            return addFormWithError(model, patientName, patientPhone, doctorId, null,
                    "Format de date ou d’heure invalide.");
        }

        if (doctorId == null) {
            return addFormWithError(
                    model,
                    patientName,
                    patientPhone,
                    null,
                    appointmentDate,
                    "Choisissez un médecin. Si la liste est vide, démarrez le backend et vérifiez la connexion.");
        }

        AppointmentCreatePayload payload = new AppointmentCreatePayload();
        payload.setPatientName(patientName != null ? patientName.trim() : "");
        payload.setPatientPhone(patientPhone != null ? patientPhone.trim() : "");
        payload.setAppointmentDate(appointmentDate);
        payload.setDoctorId(doctorId);
        try {
            String jsonBody = objectMapper.writeValueAsString(payload);
            restClient.post()
                    .uri("/appointments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(jsonBody)
                    .retrieve()
                    .toBodilessEntity();
            HttpSession session = request.getSession(true);
            session.setAttribute(
                    SESSION_RDV_CREATED_MSG,
                    "Le rendez-vous a été ajouté avec succès. Il figure dans la liste ci-dessous.");
            return "redirect:/appointments";
        } catch (JsonProcessingException ex) {
            return addFormWithError(
                    model,
                    patientName,
                    patientPhone,
                    doctorId,
                    appointmentDate,
                    "Erreur interne de préparation des données. Réessayez ou contactez le support.");
        } catch (RestClientResponseException ex) {
            List<DoctorDto> doctors = List.of();
            try {
                List<DoctorDto> fetched =
                        restClient.get().uri("/doctors").retrieve().body(new ParameterizedTypeReference<>() {});
                if (fetched != null) {
                    doctors = fetched;
                }
            } catch (RestClientException ignored) {
                // garde liste vide
            }
            model.addAttribute("doctors", doctors);
            model.addAttribute("patientName", patientName);
            model.addAttribute("patientPhone", patientPhone);
            model.addAttribute("doctorId", doctorId);
            model.addAttribute("appointmentDateUi", appointmentDate.format(DATETIME_LOCAL));
            model.addAttribute("errorMessage", extractApiError(ex.getResponseBodyAsString()));
            return "appointments/add";
        } catch (RestClientException ex) {
            List<DoctorDto> doctors = List.of();
            try {
                List<DoctorDto> fetched =
                        restClient.get().uri("/doctors").retrieve().body(new ParameterizedTypeReference<>() {});
                if (fetched != null) {
                    doctors = fetched;
                }
            } catch (RestClientException ignored) {
                // garde liste vide
            }
            model.addAttribute("doctors", doctors);
            model.addAttribute("patientName", patientName);
            model.addAttribute("patientPhone", patientPhone);
            model.addAttribute("doctorId", doctorId);
            model.addAttribute("appointmentDateUi", appointmentDate.format(DATETIME_LOCAL));
            model.addAttribute(
                    "errorMessage",
                    "Connexion au serveur impossible. Démarrez le backend (port 8083 par défaut) et vérifiez "
                            + "« benali.api.base-url » dans application.properties (ex. http://localhost:8083/api). "
                            + "Détail : "
                            + ex.getMessage());
            return "appointments/add";
        }
    }

    private String addFormWithError(
            Model model,
            String patientName,
            String patientPhone,
            Long doctorId,
            LocalDateTime appointmentDate,
            String message) {
        List<DoctorDto> doctors = List.of();
        try {
            List<DoctorDto> fetched =
                    restClient.get().uri("/doctors").retrieve().body(new ParameterizedTypeReference<>() {});
            if (fetched != null) {
                doctors = fetched;
            }
        } catch (RestClientException ignored) {
            // conserve liste vide
        }
        model.addAttribute("doctors", doctors);
        model.addAttribute("patientName", patientName);
        model.addAttribute("patientPhone", patientPhone);
        model.addAttribute("doctorId", doctorId);
        if (appointmentDate != null) {
            model.addAttribute("appointmentDateUi", appointmentDate.format(DATETIME_LOCAL));
        }
        model.addAttribute("errorMessage", message);
        return "appointments/add";
    }

    /** Parse les valeurs de {@code datetime-local} (avec ou sans secondes). */
    private static LocalDateTime parseAppointmentDateTime(String raw) throws DateTimeParseException {
        try {
            return LocalDateTime.parse(raw);
        } catch (DateTimeParseException first) {
            if (raw.length() == 16 && raw.charAt(10) == 'T') {
                return LocalDateTime.parse(raw + ":00");
            }
            throw first;
        }
    }

    private String extractApiError(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return "Impossible d’enregistrer le rendez-vous. Vérifiez les données.";
        }
        try {
            JsonNode node = objectMapper.readTree(responseBody);
            if (node.hasNonNull("error")) {
                String msg = node.get("error").asText();
                if (!msg.isBlank()) {
                    return msg;
                }
            }
        } catch (Exception ignored) {
            // fall through
        }
        if (responseBody.length() > 280) {
            return "Impossible d’enregistrer le rendez-vous. Vérifiez les données.";
        }
        return responseBody.trim();
    }

    private static void consumeSessionRdvCreatedMessage(HttpServletRequest request, Model model) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        Object msg = session.getAttribute(SESSION_RDV_CREATED_MSG);
        if (msg instanceof String s && !s.isBlank()) {
            model.addAttribute("successMessage", s);
            session.removeAttribute(SESSION_RDV_CREATED_MSG);
        }
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            AppointmentDto appointment =
                    restClient.get().uri("/appointments/{id}", id).retrieve().body(AppointmentDto.class);
            if (appointment == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Rendez-vous introuvable.");
                return "redirect:/appointments";
            }
            model.addAttribute("appointment", appointment);
            boolean editable =
                    appointment.getStatus() != null && "SCHEDULED".equalsIgnoreCase(appointment.getStatus().trim());
            model.addAttribute("statusEditable", editable);
            return "appointments/edit";
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                redirectAttributes.addFlashAttribute("errorMessage", "Rendez-vous introuvable.");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Impossible de charger le rendez-vous.");
            }
            return "redirect:/appointments";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateStatus(
            @PathVariable("id") Long id, @RequestParam("status") String status, RedirectAttributes redirectAttributes) {
        try {
            restClient.put().uri("/appointments/{id}/status", id).body(Map.of("status", status)).retrieve().toBodilessEntity();
            redirectAttributes.addFlashAttribute("successMessage", "Statut du rendez-vous mis à jour.");
            return "redirect:/appointments";
        } catch (RestClientResponseException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", extractApiError(ex.getResponseBodyAsString()));
            return "redirect:/appointments/edit/" + id;
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            restClient.delete().uri("/appointments/{id}", id).retrieve().toBodilessEntity();
            redirectAttributes.addFlashAttribute("successMessage", "Rendez-vous supprimé avec succès.");
        } catch (RestClientResponseException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Suppression du rendez-vous impossible.");
        }
        return "redirect:/appointments";
    }
}
