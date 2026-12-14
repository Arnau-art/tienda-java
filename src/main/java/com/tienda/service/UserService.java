package com.tienda.service;

import com.tienda.entity.User;
import com.tienda.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserService implements UserDetailsService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Carga el usuario por email para Spring Security (equivalente al
     * app_user_provider entity de security.yaml).
     *
     * Compatible con los hashes bcrypt ($2y$) generados por Symfony:
     * el validador de BCrypt de Spring Security acepta el prefijo $2y.
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = repository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + email));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRoles().stream()
                        .map(r -> r.replaceFirst("^ROLE_", ""))
                        .toArray(String[]::new))
                .build();
    }

    public boolean emailExists(String email) {
        return repository.existsByEmail(email);
    }

    /**
     * Registra un nuevo usuario con la contraseña cifrada en bcrypt (nunca en texto plano).
     * Equivalente al RegistrationController original.
     */
    @Transactional
    public User register(String email, String plainPassword) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(plainPassword));
        user.setRoles(List.of());
        return repository.save(user);
    }
}
