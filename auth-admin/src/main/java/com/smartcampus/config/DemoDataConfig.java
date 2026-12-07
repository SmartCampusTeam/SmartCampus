package com.smartcampus.config;

import com.smartcampus.entity.AppUser;
import com.smartcampus.entity.Role;
import com.smartcampus.repository.*;
import com.smartcampus.entity.Room;
import com.smartcampus.entity.Reservation;
import com.smartcampus.entity.StatutReservation;
import java.time.*;

import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("local-demo")
public class DemoDataConfig {

    @Bean
    CommandLineRunner initUsers(
            UserRepository repository,
            PasswordEncoder encoder,
            RoomRepository rooms, ReservationRepository reservations,
            @Value("${SMARTCAMPUS_DEMO_PASSWORD}")
            String password) {

        return args -> {

            createUser(
                repository, encoder,
                "Administrateur Test",
                "admin@smartcampus.local",
                password, Role.ADMIN
            );

            createUser(
                repository, encoder,
                "Enseignant Test",
                "enseignant@smartcampus.local",
                password, Role.ENSEIGNANT
            );

            createUser(
                repository, encoder,
                "Etudiant Test",
                "etudiant@smartcampus.local",
                password, Role.ETUDIANT_RESPONSABLE
            );
            if (rooms.count() == 0) {
                Room a = rooms.save(new Room("Salle A01", "A", 40));
                Room b = rooms.save(new Room("Salle B02", "B", 30));
                Room c = rooms.save(new Room("Amphi 1", "A", 120));
                LocalDate day = LocalDate.now(ZoneId.of("Africa/Casablanca")).plusDays(2);
                AppUser teacher = repository.findByEmail("enseignant@smartcampus.local").orElseThrow();
                AppUser student = repository.findByEmail("etudiant@smartcampus.local").orElseThrow();
                reservations.save(new Reservation(teacher,a,day,LocalTime.of(9,0),LocalTime.of(11,0),20,"Rattrapage (demo)",StatutReservation.EN_ATTENTE));
                reservations.save(new Reservation(student,b,day,LocalTime.of(14,0),LocalTime.of(16,0),15,"Activite club (demo)",StatutReservation.EN_ATTENTE));
                reservations.save(new Reservation(teacher,c,day,LocalTime.of(10,0),LocalTime.of(12,0),50,"Formation (demo)",StatutReservation.VALIDEE));
            }
        };
    }

    private void createUser(
            UserRepository repository,
            PasswordEncoder encoder,
            String name,
            String email,
            String password,
            Role role) {

        if (!repository.existsByEmail(email)) {

            AppUser user = new AppUser(
                name,
                email,
                encoder.encode(password),
                role
            );

            repository.save(user);
        }
    }
}