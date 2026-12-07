package com.ecole.reservation.config;

import com.ecole.reservation.domain.Utilisateur;
import com.ecole.reservation.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.beans.factory.annotation.Value;

import java.util.Locale;

@Configuration
@EnableWebSecurity
@Profile("!k8s-demo")
@RequiredArgsConstructor
public class SecurityConfig {

    private final UtilisateurRepository utilisateurRepository;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> utilisateurRepository
                .findByEmailIgnoreCase(username.trim().toLowerCase(Locale.ROOT))
                .filter(this::isStudent)
                .map(utilisateur -> User.withUsername(utilisateur.getEmail())
                        .password(asDelegatingPassword(utilisateur.getPasswordHash()))
                        .roles("ETUDIANT")
                        .disabled(!utilisateur.isActive())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable : " + username));
    }

    private boolean isStudent(Utilisateur utilisateur) {
        return "ETUDIANT".equals(utilisateur.getRole())
                || "ETUDIANT_RESPONSABLE".equals(utilisateur.getRole());
    }

    private static String asDelegatingPassword(String encodedPassword) {
        if (encodedPassword.startsWith("$2a$")
                || encodedPassword.startsWith("$2b$")
                || encodedPassword.startsWith("$2y$")) {
            return "{bcrypt}" + encodedPassword;
        }
        return encodedPassword;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
                HttpSecurity http,
                @Value("${smartcampus.sso.login-url:http://localhost:8083/}") String loginUrl)
                throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/js/**", "/h2-console/**").permitAll()
                            .requestMatchers("/login", "/sso/consume").permitAll()
                        .requestMatchers("/etudiant/**").hasRole("ETUDIANT")
                        .anyRequest().authenticated()
                )
                    .exceptionHandling(exceptions -> exceptions
                            .authenticationEntryPoint((request, response, exception) ->
                                    response.sendRedirect(loginUrl))
                    )
                    .formLogin(AbstractHttpConfigurer::disable)
                .logout(logout -> logout
                            .logoutSuccessUrl(loginUrl)
                )
                    .csrf(csrf -> csrf.ignoringRequestMatchers("/sso/consume", "/h2-console/**"))
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }
}