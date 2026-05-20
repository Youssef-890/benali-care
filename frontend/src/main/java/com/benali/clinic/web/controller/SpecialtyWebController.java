package com.benali.clinic.web.controller;

import com.benali.clinic.web.dto.SpecialtyDto;
import java.util.List;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/specialties")
public class SpecialtyWebController {
    private final RestClient restClient;

    public SpecialtyWebController(RestClient apiClient) {
        this.restClient = apiClient;
    }

    @GetMapping
    public String list(Model model) {
        List<SpecialtyDto> specialties = restClient.get().uri("/specialties").retrieve().body(new ParameterizedTypeReference<>() {});
        model.addAttribute("specialties", specialties == null ? List.of() : specialties);
        return "specialties/list";
    }

    @GetMapping("/add")
    public String addForm() {
        return "specialties/add";
    }

    @PostMapping("/add")
    public String add(@RequestParam("name") String name) {
        SpecialtyDto dto = new SpecialtyDto();
        dto.setName(name);
        restClient.post().uri("/specialties").body(dto).retrieve().toBodilessEntity();
        return "redirect:/specialties";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            restClient.delete().uri("/specialties/{id}", id).retrieve().toBodilessEntity();
            redirectAttributes.addFlashAttribute("successMessage", "Spécialité supprimée avec succès.");
        } catch (RestClientResponseException ex) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Suppression refusée: cette spécialité contient des médecins.");
        }
        return "redirect:/specialties";
    }
}
