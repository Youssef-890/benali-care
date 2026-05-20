package com.benali.clinic.web.controller;

import com.benali.clinic.web.dto.DoctorDto;
import com.benali.clinic.web.dto.SpecialtyDto;
import java.util.List;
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
@RequestMapping("/doctors")
public class DoctorWebController {
    private final RestClient restClient;

    public DoctorWebController(RestClient apiClient) {
        this.restClient = apiClient;
    }

    private static final String ERR_API =
            "Impossible de joindre l’API. Démarrez le backend (port 8083), MySQL, puis vérifiez benali.api.base-url dans application.properties.";

    @GetMapping
    public String list(Model model) {
        List<DoctorDto> doctors = List.of();
        try {
            List<DoctorDto> body =
                    restClient.get().uri("/doctors").retrieve().body(new ParameterizedTypeReference<>() {});
            if (body != null) {
                doctors = body;
            }
        } catch (RestClientException ex) {
            model.addAttribute("errorMessage", ERR_API);
        }
        model.addAttribute("doctors", doctors);
        return "doctors/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        List<SpecialtyDto> specialties = List.of();
        try {
            List<SpecialtyDto> body =
                    restClient.get().uri("/specialties").retrieve().body(new ParameterizedTypeReference<>() {});
            if (body != null) {
                specialties = body;
            }
        } catch (RestClientException ex) {
            model.addAttribute(
                    "errorMessage",
                    "Impossible de charger les spécialités. " + ERR_API);
        }
        model.addAttribute("specialties", specialties);
        return "doctors/add";
    }

    @PostMapping("/add")
    public String add(
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            @RequestParam("phone") String phone,
            @RequestParam("specialtyId") Long specialtyId,
            RedirectAttributes redirectAttributes) {
        DoctorDto doctor = new DoctorDto();
        doctor.setFirstName(firstName);
        doctor.setLastName(lastName);
        doctor.setPhone(phone);
        SpecialtyDto specialty = new SpecialtyDto();
        specialty.setId(specialtyId);
        doctor.setSpecialty(specialty);
        try {
            restClient.post()
                    .uri("/doctors")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(doctor)
                    .retrieve()
                    .toBodilessEntity();
            return "redirect:/doctors";
        } catch (RestClientResponseException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Enregistrement refusé par le serveur. Vérifiez les données ou les doublons.");
            return "redirect:/doctors/add";
        } catch (RestClientException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ERR_API);
            return "redirect:/doctors/add";
        }
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            DoctorDto doctor = restClient.get().uri("/doctors/{id}", id).retrieve().body(DoctorDto.class);
            List<SpecialtyDto> specialties =
                    restClient.get().uri("/specialties").retrieve().body(new ParameterizedTypeReference<>() {});
            if (doctor == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Médecin introuvable.");
                return "redirect:/doctors";
            }
            model.addAttribute("doctor", doctor);
            model.addAttribute("specialties", specialties == null ? List.of() : specialties);
            return "doctors/edit";
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                redirectAttributes.addFlashAttribute("errorMessage", "Médecin introuvable.");
            } else {
                redirectAttributes.addFlashAttribute(
                        "errorMessage", "Impossible de charger ce médecin. Réessayez ou vérifiez le backend.");
            }
            return "redirect:/doctors";
        } catch (RestClientException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ERR_API);
            return "redirect:/doctors";
        }
    }

    @PostMapping("/edit/{id}")
    public String edit(
            @PathVariable("id") Long id,
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            @RequestParam("phone") String phone,
            @RequestParam("specialtyId") Long specialtyId,
            RedirectAttributes redirectAttributes) {
        DoctorDto doctor = new DoctorDto();
        doctor.setFirstName(firstName);
        doctor.setLastName(lastName);
        doctor.setPhone(phone);
        SpecialtyDto specialty = new SpecialtyDto();
        specialty.setId(specialtyId);
        doctor.setSpecialty(specialty);
        try {
            restClient.put()
                    .uri("/doctors/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(doctor)
                    .retrieve()
                    .toBodilessEntity();
            return "redirect:/doctors";
        } catch (RestClientResponseException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Mise à jour refusée. Vérifiez les données ou réessayez.");
            return "redirect:/doctors/edit/" + id;
        } catch (RestClientException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ERR_API);
            return "redirect:/doctors/edit/" + id;
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            restClient.delete().uri("/doctors/{id}", id).retrieve().toBodilessEntity();
            redirectAttributes.addFlashAttribute("successMessage", "Médecin supprimé avec succès.");
        } catch (RestClientResponseException ex) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Suppression refusée: ce médecin a des rendez-vous.");
        } catch (RestClientException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ERR_API);
        }
        return "redirect:/doctors";
    }
}
