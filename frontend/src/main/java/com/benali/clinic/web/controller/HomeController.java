package com.benali.clinic.web.controller;

import com.benali.clinic.web.dto.AppointmentDto;
import com.benali.clinic.web.dto.DoctorDto;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Controller
public class HomeController {

    private static final DateTimeFormatter CLOCK_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final ZoneId clinicZone;
    /** Texte affiché (ex. Tétouan (Maroc)), distinct de l’identifiant IANA (ex. Africa/Casablanca). */
    private final String clinicTimezoneCaption;
    private final RestClient restClient;
    private final String releaseVersion;
    private final String applicationName;

    public HomeController(
            RestClient apiClient,
            Environment env,
            @Value("${app.release.version:1.0.0}") String releaseVersion,
            @Value("${spring.application.name:benali-care}") String applicationName) {
        this.restClient = apiClient;
        String zoneId = env.getProperty("app.clinic.timezone", "Africa/Casablanca");
        if (zoneId == null || zoneId.isBlank()) {
            zoneId = "Africa/Casablanca";
        }
        this.clinicZone = ZoneId.of(zoneId);
        this.clinicTimezoneCaption = env.getProperty("app.clinic.timezone.caption", "Tétouan (Maroc)");
        this.releaseVersion = releaseVersion;
        this.applicationName = applicationName;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        LocalDate todayDate = LocalDate.now(clinicZone);
        String jourFrancais = frenchCalendarDate(todayDate);

        model.addAttribute(
                "welcomeSentence",
                "Bienvenue, nous sommes le " + jourFrancais + ".");
        model.addAttribute("todayIso", todayDate.toString());
        model.addAttribute("jourFrancais", jourFrancais);
        model.addAttribute("todayFormatted", jourFrancais);
        model.addAttribute("today", todayDate);

        List<DoctorDto> doctors =
                fetchDoctors().stream().filter(Objects::nonNull).toList();
        List<AppointmentDto> allAppointments = fetchAllAppointments();
        List<AppointmentDto> todayAppointments = new ArrayList<>(fetchAppointmentsForDate(todayDate));
        todayAppointments.sort(Comparator.comparing(
                AppointmentDto::getAppointmentDate, Comparator.nullsLast(Comparator.naturalOrder())));

        long cancelledCount =
                allAppointments.stream().filter(a -> "CANCELLED".equalsIgnoreCase(statusOf(a))).count();
        long scheduledCount =
                allAppointments.stream().filter(a -> "SCHEDULED".equalsIgnoreCase(statusOf(a))).count();

        YearMonth moisCourant = YearMonth.from(todayDate);
        long annulesCeMois = allAppointments.stream()
                .filter(a -> "CANCELLED".equalsIgnoreCase(statusOf(a)))
                .filter(a -> a.getAppointmentDate() != null
                        && YearMonth.from(a.getAppointmentDate().toLocalDate()).equals(moisCourant))
                .count();
        long rdvCeMois = allAppointments.stream()
                .filter(a -> a.getAppointmentDate() != null
                        && YearMonth.from(a.getAppointmentDate().toLocalDate()).equals(moisCourant))
                .count();

        Comparator<DoctorDto> byName = Comparator.comparing(
                (DoctorDto d) -> d.getLastName() == null ? "" : d.getLastName(),
                String.CASE_INSENSITIVE_ORDER);
        List<DoctorDto> doctorsPreview = previewDoctors(doctors, byName);
        if (!doctors.isEmpty() && doctorsPreview.isEmpty()) {
            doctorsPreview = List.copyOf(doctors.subList(0, Math.min(12, doctors.size())));
        }

        long doctorCount = doctors.size();
        long todayRdvCount = todayAppointments.size();

        model.addAttribute("doctorCount", doctorCount);
        model.addAttribute("doctorCountStr", Long.toString(doctorCount));
        model.addAttribute("doctorsPreview", doctorsPreview);
        model.addAttribute("todayAppointments", todayAppointments);
        model.addAttribute("cancelledCount", cancelledCount);
        model.addAttribute("scheduledCount", scheduledCount);
        model.addAttribute("annulesCeMois", annulesCeMois);
        model.addAttribute("rdvCeMois", rdvCeMois);
        model.addAttribute("todayRdvCount", todayRdvCount);
        /* Chaînes pour compatibilité éventuelle d’anciens fragments */
        model.addAttribute("cancelledStr", Long.toString(cancelledCount));
        model.addAttribute("scheduledStr", Long.toString(scheduledCount));
        model.addAttribute("annulesMoisStr", Long.toString(annulesCeMois));
        model.addAttribute("rdvMoisStr", Long.toString(rdvCeMois));
        model.addAttribute("todayRdvStr", Long.toString(todayRdvCount));
        model.addAttribute("topDoctors", doctorsPreview);
        model.addAttribute("dashboardDoctors", doctorsPreview);

        model.addAttribute("clinicTimeZoneLabel", clinicTimezoneCaption);
        model.addAttribute("benaliTimeZoneId", clinicZone.getId());
        model.addAttribute("benaliClockTime", ZonedDateTime.now(clinicZone).format(CLOCK_FMT));

        return "index";
    }

    @GetMapping("/settings")
    public String settings(Model model, Authentication authentication) {
        boolean isAdmin = authentication != null
                && authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .anyMatch("ROLE_ADMIN"::equals);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("clinicTimeZoneLabel", clinicTimezoneCaption);
        model.addAttribute("benaliTimeZoneId", clinicZone.getId());
        model.addAttribute("benaliClockTime", ZonedDateTime.now(clinicZone).format(CLOCK_FMT));
        model.addAttribute("appReleaseVersion", releaseVersion);
        model.addAttribute("appDisplayName", applicationName);
        return "settings";
    }

    private List<DoctorDto> fetchDoctors() {
        try {
            List<DoctorDto> body = restClient.get().uri("/doctors").retrieve()
                    .body(new ParameterizedTypeReference<List<DoctorDto>>() {});
            return body != null ? body : List.of();
        } catch (RestClientException ex) {
            return List.of();
        }
    }

    private List<AppointmentDto> fetchAllAppointments() {
        try {
            List<AppointmentDto> body = restClient.get().uri("/appointments").retrieve()
                    .body(new ParameterizedTypeReference<List<AppointmentDto>>() {});
            return body != null ? body : List.of();
        } catch (RestClientException ex) {
            return List.of();
        }
    }

    private List<AppointmentDto> fetchAppointmentsForDate(LocalDate date) {
        try {
            List<AppointmentDto> body = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/appointments/date").queryParam("date", date).build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<AppointmentDto>>() {});
            return body != null ? body : List.of();
        } catch (RestClientException ex) {
            return List.of();
        }
    }

    /**
     * Date en français (jour + mois écrits), indépendante des données de locale du JDK.
     * Ex. : Mercredi 30 avril 2026
     */
    private static String frenchCalendarDate(LocalDate d) {
        String[] jours = {"", "lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi", "dimanche"};
        String[] mois = {"", "janvier", "février", "mars", "avril", "mai", "juin", "juillet", "août",
                "septembre", "octobre", "novembre", "décembre"};
        int dow = d.getDayOfWeek().getValue();
        String out = jours[dow] + " " + d.getDayOfMonth() + " " + mois[d.getMonthValue()] + " " + d.getYear();
        return Character.toUpperCase(out.charAt(0)) + out.substring(1);
    }

    private static List<DoctorDto> previewDoctors(List<DoctorDto> doctors, Comparator<DoctorDto> byName) {
        if (doctors == null || doctors.isEmpty()) {
            return List.of();
        }
        List<DoctorDto> copy = new ArrayList<>(doctors);
        try {
            copy.sort(byName);
        } catch (Exception ignored) {
            // garde l’ordre API
        }
        int end = Math.min(12, copy.size());
        return List.copyOf(copy.subList(0, end));
    }

    /** Statut JSON (enum ou chaîne) normalisé pour les filtres du dashboard */
    private static String statusOf(AppointmentDto a) {
        if (a == null || a.getStatus() == null) {
            return "";
        }
        return a.getStatus().trim();
    }
}
