package org.stepup.backend.config;

import java.io.IOException;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.stepup.backend.persistence.AdminUserRepository;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, ObjectMapper objectMapper) throws Exception {
        CookieCsrfTokenRepository csrfRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfRepository.setCookiePath("/");

        return http
            .cors(cors -> { })
            .csrf(csrf -> csrf
                .csrfTokenRepository(csrfRepository)
                .csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler())
                .ignoringRequestMatchers("/api/contact"))
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers(
                    "/api/health",
                    "/api/site-content",
                    "/api/profile",
                    "/api/programs",
                    "/api/highlights",
                    "/api/social-content",
                    "/api/contact",
                    "/api/auth/csrf",
                    "/api/admin/login"
                ).permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().permitAll()
            )
            .formLogin(form -> form
                .loginProcessingUrl("/api/admin/login")
                .successHandler((request, response, authentication) ->
                    writeJson(response, HttpStatus.OK, objectMapper, Map.of(
                        "username", authentication.getName(),
                        "authenticated", true
                    )))
                .failureHandler((request, response, exception) ->
                    writeJson(response, HttpStatus.UNAUTHORIZED, objectMapper, Map.of(
                        "message", "Invalid username or password."
                    )))
            )
            .logout(logout -> logout
                .logoutUrl("/api/admin/logout")
                .logoutSuccessHandler((request, response, authentication) ->
                    writeJson(response, HttpStatus.OK, objectMapper, Map.of("authenticated", false)))
                .deleteCookies("JSESSIONID")
            )
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint((request, response, exception) ->
                    writeJson(response, HttpStatus.UNAUTHORIZED, objectMapper, Map.of(
                        "message", "Authentication is required."
                    )))
                .accessDeniedHandler((request, response, exception) ->
                    writeJson(response, HttpStatus.FORBIDDEN, objectMapper, Map.of(
                        "message", "The request was denied. Refresh the page and try again."
                    )))
            )
            .httpBasic(AbstractHttpConfigurer::disable)
            .build();
    }

    @Bean
    UserDetailsService userDetailsService(AdminUserRepository adminUserRepository) {
        return username -> adminUserRepository.findByUsernameIgnoreCase(username)
            .map(admin -> User.withUsername(admin.getUsername())
                .password(admin.getPasswordHash())
                .roles("ADMIN")
                .disabled(!admin.isEnabled())
                .build())
            .orElseThrow(() -> new org.springframework.security.core.userdetails.UsernameNotFoundException(
                "Admin user not found"
            ));
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private static void writeJson(
        HttpServletResponse response,
        HttpStatus status,
        ObjectMapper objectMapper,
        Map<String, ?> body
    ) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), body);
    }
}
