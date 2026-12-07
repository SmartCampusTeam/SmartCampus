package com.smartcampus.controller;

import com.smartcampus.dto.StudentReservationForm;
import com.smartcampus.entity.AppUser;
import com.smartcampus.entity.Role;
import com.smartcampus.repository.RoomRepository;
import com.smartcampus.service.StudentReservationService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/etudiant")
public class StudentReservationController {

    private final StudentReservationService reservations;
    private final RoomRepository rooms;

    public StudentReservationController(
            StudentReservationService reservations,
            RoomRepository rooms) {
        this.reservations = reservations;
        this.rooms = rooms;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        AppUser student = reservations.getStudent(authentication.getName());
        model.addAttribute("etudiant", student);
        model.addAttribute(
                "isChefDeClub",
                student.getRole() == Role.ETUDIANT_RESPONSABLE);
        model.addAttribute(
                "reservations",
                reservations.listForStudent(student.getEmail()));
        return "etudiant/dashboard";
    }

    @GetMapping("/reservations/nouvelle")
    public String showForm(Authentication authentication, Model model) {
        AppUser student = reservations.getStudent(authentication.getName());
        model.addAttribute("etudiant", student);
        model.addAttribute("reservationForm", new StudentReservationForm());
        model.addAttribute("salles", rooms.findByActiveTrueOrderByNameAsc());
        return "etudiant/reservation-form";
    }

    @PostMapping("/reservations")
    public String createReservation(
            @Valid @ModelAttribute("reservationForm") StudentReservationForm form,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {
        AppUser student = reservations.getStudent(authentication.getName());
        if (bindingResult.hasErrors()) {
            populateForm(model, student);
            return "etudiant/reservation-form";
        }

        try {
            reservations.create(student.getEmail(), form);
            redirectAttributes.addFlashAttribute(
                    "success",
                    "Votre demande de réservation a bien été envoyée. "
                            + "Elle attend la validation de l'administration.");
            return "redirect:/etudiant/dashboard";
        } catch (IllegalArgumentException exception) {
            bindingResult.reject("reservation.error", exception.getMessage());
            populateForm(model, student);
            return "etudiant/reservation-form";
        }
    }

    private void populateForm(Model model, AppUser student) {
        model.addAttribute("etudiant", student);
        model.addAttribute("salles", rooms.findByActiveTrueOrderByNameAsc());
    }
}
