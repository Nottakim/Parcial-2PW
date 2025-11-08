package co.edu.usco.pw.spring_restful_swagger.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import co.edu.usco.pw.spring_restful_swagger.service.UserDetailsServiceImpl;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;

    public SecurityConfig(UserDetailsServiceImpl userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationSuccessHandler successHandler) throws Exception {
        http
            // Excluir CSRF para endpoints API internos (facilitar pruebas con curl/HTTP Basic)
            .csrf(csrf -> csrf.ignoringRequestMatchers(
                    new AntPathRequestMatcher("/parqueaderos/**"),
                    new AntPathRequestMatcher("/tiposvehiculo/**")
            ))
            // Habilitar CSRF por defecto para que ${_csrf} esté disponible en plantillas
            .authorizeHttpRequests(auth -> auth
                // permitir recursos estáticos, login y swagger
                .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", "/login", "/auth/**", "/error", "/403", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                // rutas de acomodador
                .requestMatchers("/acomodador/**", "/acomodador").hasRole("ACOMODADOR")
                // restringir endpoints por roles
                .requestMatchers("/admin/**", "/admin").hasRole("ADMINISTRADOR")
                .requestMatchers("/user/**", "/user").hasRole("CLIENTE")
                .anyRequest().authenticated())
            // usar página de login personalizada y redirigir según rol tras login exitoso
            .formLogin(form -> form.loginPage("/login").successHandler(successHandler).permitAll())
            // página personalizada de acceso denegado
            .exceptionHandling(ex -> ex.accessDeniedPage("/403"))
            // configurar logout
            .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout").permitAll())
            .httpBasic(customizer -> {});
        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return new CustomAuthenticationSuccessHandler();
    }
}