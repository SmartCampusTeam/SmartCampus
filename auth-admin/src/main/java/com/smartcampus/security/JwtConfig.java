package com.smartcampus.security;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import com.smartcampus.repository.UserRepository;
import org.springframework.security.oauth2.core.*;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

@Configuration
public class JwtConfig {

    @Bean
    public SecretKey jwtSecretKey()
            throws NoSuchAlgorithmException {

        KeyGenerator generator =
                KeyGenerator.getInstance("HmacSHA256");

        generator.init(256);

        return generator.generateKey();
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey key) {

        return NimbusJwtEncoder
                .withSecretKey(key)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    public JwtDecoder jwtDecoder(
            SecretKey key,
            UserRepository repository) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        OAuth2TokenValidator<Jwt> accountValidator = jwt -> {

            boolean valid = jwt.getSubject() != null && repository
                .findByEmail(jwt.getSubject())
                .filter(user -> user.isActive())
                .filter(user -> List.of(
                    user.getRole().name()
                ).equals(
                    jwt.getClaimAsStringList("roles")
                ))
                .isPresent();

            if (valid) {
                return OAuth2TokenValidatorResult.success();
            }

            return OAuth2TokenValidatorResult.failure(
                new OAuth2Error(
                    "invalid_token",
                    "Compte ou droits invalides",
                    null
                )
            );
        };

        decoder.setJwtValidator(
            new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(
                    "smartcampus"
                ),
                accountValidator
            )
        );

        return decoder;
    }
}
