package com.example.smartparking.config;

import com.example.smartparking.security.JwtAuthenticationFilter;
import com.example.smartparking.security.RestAccessDeniedHandler;
import com.example.smartparking.security.RestAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

/**
 * Configurazione Spring Security stateless con autenticazione Bearer JWT.
 * <p>
 * Le autorizzazioni a grana fine sono espresse con {@code @PreAuthorize} sui controller;
 * qui si definiscono solo gli endpoint pubblici e la regola "tutto il resto richiede autenticazione".
 * <p>
 * Si usano {@code PathPatternRequestMatcher} espliciti perché, con la console H2 registrata come
 * servlet aggiuntiva, i matcher MVC impliciti risulterebbero ambigui.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RestAuthenticationEntryPoint authenticationEntryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;

    /** true solo nel profilo dev (vedi application-dev.yml). */
    @Value("${spring.h2.console.enabled:false}")
    private boolean h2ConsoleEnabled;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(auth -> {
                    PathPatternRequestMatcher.Builder matcher = PathPatternRequestMatcher.withDefaults();
                    auth.requestMatchers(
                            matcher.matcher(HttpMethod.POST, "/api/auth/register"),
                            matcher.matcher(HttpMethod.POST, "/api/auth/login"),
                            matcher.matcher("/error")).permitAll();
                    if (h2ConsoleEnabled) {
                        auth.requestMatchers(matcher.matcher("/h2-console/**")).permitAll();
                    }
                    auth.anyRequest().authenticated();
                })
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        if (h2ConsoleEnabled) {
            // La console H2 usa frame: si allenta X-Frame-Options solo in sviluppo (stessa origine).
            http.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        }
        return http.build();
    }

    /**
     * Il filtro JWT è un @Component: senza questa registrazione disabilitata Spring Boot
     * lo aggiungerebbe anche alla catena dei filtri servlet, eseguendolo due volte.
     */
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(JwtAuthenticationFilter filter) {
        FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }
}
