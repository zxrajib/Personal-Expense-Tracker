
package com.razib.expensetracker.config;

import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.security.web.SecurityFilterChain;

import com.razib.expensetracker.modules.user.repository.UserRepository;

@Configuration
public class SecurityConfig {

    // Password hashing
    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder(12);
    }


    // JWT secret key
    @Bean
    public SecretKey jwtSecretKey(
        @Value("${app.jwt.secret}") String secret
    ) {

        byte[] key = Base64.getDecoder().decode(secret);

        if (key.length < 32) {

            throw new IllegalArgumentException(
                "JWT secret must be at least 32 bytes"
            );
        }

        return new SecretKeySpec(key, "HmacSHA256");
    }


    // JWT Encoder
    @Bean
    public JwtEncoder jwtEncoder(SecretKey key) {

        return NimbusJwtEncoder
            .withSecretKey(key)
            .algorithm(MacAlgorithm.HS256)
            .build();
    }


    // JWT Decoder
    @Bean
    public JwtDecoder jwtDecoder(SecretKey key) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder
            .withSecretKey(key)
            .macAlgorithm(MacAlgorithm.HS256)
            .build();

        decoder.setJwtValidator(
            JwtValidators.createDefaultWithIssuer(
                "expense-tracker-api"
            )
        );

        return decoder;
    }


    // Security Filter Chain
    @Bean
    public SecurityFilterChain securityFilterChain(
        HttpSecurity http,
        UserRepository users,

        @Value("${app.finance.owner-id:0}")
        long ownerId

    ) throws Exception {

        http
            .csrf(AbstractHttpConfigurer::disable)

            .formLogin(AbstractHttpConfigurer::disable)

            .httpBasic(AbstractHttpConfigurer::disable)

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                // Public APIs
                .requestMatchers(
                    "/api/auth/register",
                    "/api/auth/login",
                    "/v3/api-docs/**",
                    "/swagger-ui/**",
                    "/swagger-ui.html"
                ).permitAll()

                // Authenticated user profile
                .requestMatchers("/api/auth/me")
                .authenticated()

                // Owner-only financial APIs
                .requestMatchers(
                    "/api/categories",
                    "/api/categories/**",
                    "/api/expenses",
                    "/api/expenses/**",
                    "/api/incomes",
                    "/api/incomes/**"
                )
                .access((authentication, context) -> {

                    boolean allowed = ownerId > 0

                        && authentication.get()
                            instanceof JwtAuthenticationToken token

                        && Long.toString(ownerId)
                            .equals(token.getToken().getSubject())

                        && users.existsByIdAndActiveTrue(ownerId);

                    return new AuthorizationDecision(allowed);
                })

                .anyRequest().denyAll()
            )

            .oauth2ResourceServer(oauth ->
                oauth.jwt(Customizer.withDefaults())
            );

        return http.build();
    }
}
