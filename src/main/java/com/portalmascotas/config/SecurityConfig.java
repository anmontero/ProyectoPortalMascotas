package com.portalmascotas.config;

import com.portalmascotas.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;

    public SecurityConfig(CustomUserDetailsService customUserDetailsService) {
        this.customUserDetailsService = customUserDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                .requestMatchers(
                        "/", "/login", "/registro",
                        "/css/**", "/js/**", "/webjars/**", "/fav/**", "/img/**",
                        "/mascota/publico", "/mascota/detalle/**",
                        "/producto/catalogo", "/producto/detalle-publico/**"
                ).permitAll()
                .requestMatchers(
                        "/solicitud/solicitar", "/solicitud/mis-solicitudes",
                        "/carrito/**", "/orden/mis-ordenes", "/orden/confirmar-compra"
                ).authenticated()
                .requestMatchers(
                        "/mascota/listado", "/mascota/guardar", "/mascota/eliminar", "/mascota/modificar/**",
                        "/categoria/**", "/producto/listado", "/producto/guardar", "/producto/eliminar", "/producto/modificar/**",
                        "/usuario/**", "/rol/**",
                        "/solicitud/listado", "/solicitud/guardar", "/solicitud/eliminar",
                        "/solicitud/modificar/**", "/solicitud/aprobar", "/solicitud/rechazar",
                        "/orden/listado", "/orden/guardar", "/orden/eliminar", "/orden/modificar/**", "/orden/detalles/**",
                        "/detalle/**"
                ).hasRole("ADMIN")
                .anyRequest().authenticated()
                )
                .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
                )
                .logout(logout -> logout
                .logoutSuccessUrl("/login?logout=true")
                .permitAll()
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

        return new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) {
                return bcrypt.encode(rawPassword);
            }

            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                if (encodedPassword == null) {
                    return false;
                }
                if (encodedPassword.startsWith("$2a$")
                        || encodedPassword.startsWith("$2b$")
                        || encodedPassword.startsWith("$2y$")) {
                    return bcrypt.matches(rawPassword, encodedPassword);
                }
                return rawPassword.toString().equals(encodedPassword);
            }
        };
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}