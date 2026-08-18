package com.sangconnect.config;

import com.sangconnect.entity.User;
import com.sangconnect.repository.UserRepository;
import com.sangconnect.views.LoginView;
import com.vaadin.flow.spring.security.VaadinWebSecurity;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
public class SecurityConfig extends VaadinWebSecurity {

    private final UserRepository userRepository;

    public SecurityConfig(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        super.configure(http);
        setLoginView(http, LoginView.class);
        // Redirige vers la page par défaut du rôle plutôt que de renvoyer tout le monde sur "/"
        // (sinon un admin ou une banque atterrit sur la page publique après connexion, avec
        // l'onglet de navigation qui a l'air sélectionné sans montrer le bon contenu).
        http.formLogin(form -> form.successHandler(roleBasedSuccessHandler()));
        // Par défaut Spring Security n'accepte que du POST sur /logout (protection CSRF) ;
        // notre bouton fait une navigation JS simple (GET), donc il faut l'autoriser explicitement.
        http.logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout", "GET"))
                .logoutSuccessUrl("/login?logout"));
    }

    private AuthenticationSuccessHandler roleBasedSuccessHandler() {
        return (request, response, authentication) -> {
            boolean mustChange = userRepository.findByUsername(authentication.getName())
                    .map(User::isMustChangePassword).orElse(false);
            if (mustChange) {
                response.sendRedirect("/change-password");
                return;
            }
            String target = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .filter(a -> a.startsWith("ROLE_"))
                    .findFirst()
                    .map(a -> switch (a) {
                        case "ROLE_ADMIN" -> "/admin";
                        case "ROLE_BANK" -> "/bank/dashboard";
                        case "ROLE_DONOR" -> "/donor";
                        default -> "/";
                    })
                    .orElse("/");
            response.sendRedirect(target);
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository) {
        return username -> userRepository.findByUsername(username)
                .map(SecurityConfig::toSpringUser)
                .orElseThrow(() -> new UsernameNotFoundException("Identifiants invalides"));
    }

    private static UserDetails toSpringUser(User u) {
        return org.springframework.security.core.userdetails.User
                .withUsername(u.getUsername())
                .password(u.getPasswordHash())
                .disabled(!u.isEnabled())
                .roles(u.getRole().name())
                .build();
    }
}
