package com.sangconnect.config;

import com.sangconnect.entity.BloodBank;
import com.sangconnect.entity.User;
import com.sangconnect.entity.UserRole;
import com.sangconnect.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CurrentUser {

    private final UserRepository userRepository;

    public CurrentUser(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserRole role() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return UserRole.PUBLIC;
        }
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .map(UserRole::valueOf)
                .findFirst()
                .orElse(UserRole.PUBLIC);
    }

    public Optional<String> username() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return Optional.empty();
        }
        return Optional.of(auth.getName());
    }

    public Optional<User> get() {
        return username().flatMap(userRepository::findByUsername);
    }

    /** Banque liée au compte connecté (rôle BANK uniquement) - un opérateur ne doit voir/agir
     * que sur SA banque, jamais sur les autres. */
    public Optional<BloodBank> bank() {
        return get().map(User::getBank);
    }
}
