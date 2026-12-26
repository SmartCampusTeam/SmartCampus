package com.example.demo.config;

import com.example.demo.entity.*;
import com.example.demo.entity.Batiment.Forme;
import com.example.demo.entity.Batiment.TypeBatiment;
import com.example.demo.entity.Reservation.Statut;
import com.example.demo.entity.Salle.TypeSalle;
import com.example.demo.entity.Utilisateur.Role;
import com.example.demo.repository.*;
import com.example.demo.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.transaction.annotation.Transactional;

import static com.example.demo.entity.Salle.TypeSalle.*;
@ConditionalOnProperty(
        name = "smartcampus.demo.data.enabled",
        havingValue = "true"
)
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
