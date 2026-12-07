package com.ecole.reservation.web;

import com.ecole.reservation.domain.Utilisateur;
import com.ecole.reservation.dto.ReservationForm;
import com.ecole.reservation.repository.SalleRepository;
import com.ecole.reservation.repository.UtilisateurRepository;
import com.ecole.reservation.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.context.annotation.Profile;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@Profile("!k8s-demo")
@RequestMapping("/etudiant")
@RequiredArgsConstructor
public class EtudiantController {

    private final UtilisateurRepository utilisateurRepository;
    private final SalleRepository salleRepository;
    private final ReservationService reservationService;

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        Utilisateur utilisateur = getUtilisateurConnecte(authentication);

        model.addAttribute("utilisateur", utilisateur);
        model.addAttribute("reservations",
                reservationService.listerPourUtilisateur(utilisateur.getEmail()));

        return "etudiant/dashboard";
    }

    @GetMapping("/reservations/nouvelle")
    public String afficherFormulaire(Authentication authentication, Model model) {
        model.addAttribute("utilisateur", getUtilisateurConnecte(authentication));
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
        Utilisateur utilisateur = getUtilisateurConnecte(authentication);

        if (bindingResult.hasErrors()) {
            model.addAttribute("utilisateur", utilisateur);
            model.addAttribute("salles", salleRepository.findAll());
            return "etudiant/reservation-form";
        }

        try {
            reservationService.creer(utilisateur.getEmail(), form);
            redirectAttributes.addFlashAttribute(
                    "success",
                    "Votre demande de réservation a bien été envoyée. Elle attend la validation de l'administration."
            );
            return "redirect:/etudiant/dashboard";

        } catch (IllegalArgumentException ex) {
            bindingResult.reject("reservation.error", ex.getMessage());
            model.addAttribute("utilisateur", utilisateur);
            model.addAttribute("salles", salleRepository.findAll());
            return "etudiant/reservation-form";
        }
    }

    private Utilisateur getUtilisateurConnecte(Authentication authentication) {
        return utilisateurRepository.findByEmailIgnoreCase(authentication.getName())
                .filter(user -> "ETUDIANT".equals(user.getRole())
                        || "ETUDIANT_RESPONSABLE".equals(user.getRole()))
                .filter(Utilisateur::isActive)
                .orElseThrow(() -> new IllegalStateException("Étudiant connecté introuvable ou inactif."));
    }
}