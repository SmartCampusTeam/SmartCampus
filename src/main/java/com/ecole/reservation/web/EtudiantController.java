package com.ecole.reservation.web;

import com.ecole.reservation.domain.Etudiant;
import com.ecole.reservation.dto.ReservationForm;
import com.ecole.reservation.repository.EtudiantRepository;
import com.ecole.reservation.repository.SalleRepository;
import com.ecole.reservation.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/etudiant")
@RequiredArgsConstructor
public class EtudiantController {

    private final EtudiantRepository etudiantRepository;
    private final SalleRepository salleRepository;
    private final ReservationService reservationService;

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        Etudiant etudiant = getEtudiantConnecte(authentication);

        model.addAttribute("etudiant", etudiant);
        model.addAttribute("reservations",
                reservationService.listerPourEtudiant(etudiant.getEmail()));

        return "etudiant/dashboard";
    }

    @GetMapping("/reservations/nouvelle")
    public String afficherFormulaire(Authentication authentication, Model model) {
        model.addAttribute("etudiant", getEtudiantConnecte(authentication));
        model.addAttribute("reservationForm", new ReservationForm());
        model.addAttribute("salles", salleRepository.findAll());

        return "etudiant/reservation-form";
    }

    @PostMapping("/reservations")
    public String enregistrerReservation(
            @Valid @ModelAttribute("reservationForm") ReservationForm form,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Etudiant etudiant = getEtudiantConnecte(authentication);

        if (bindingResult.hasErrors()) {
            model.addAttribute("etudiant", etudiant);
            model.addAttribute("salles", salleRepository.findAll());
            return "etudiant/reservation-form";
        }

        try {
            reservationService.creer(etudiant.getEmail(), form);
            redirectAttributes.addFlashAttribute(
                    "success",
                    "Votre demande de réservation a bien été envoyée. Elle attend la validation de l'administration."
            );
            return "redirect:/etudiant/dashboard";

        } catch (IllegalArgumentException ex) {
            bindingResult.reject("reservation.error", ex.getMessage());
            model.addAttribute("etudiant", etudiant);
            model.addAttribute("salles", salleRepository.findAll());
            return "etudiant/reservation-form";
        }
    }

    private Etudiant getEtudiantConnecte(Authentication authentication) {
        return etudiantRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Étudiant connecté introuvable."));
    }
}