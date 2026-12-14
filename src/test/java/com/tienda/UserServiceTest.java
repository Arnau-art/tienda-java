package com.tienda;

import com.tienda.entity.User;
import com.tienda.repository.UserRepository;
import com.tienda.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private UserRepository repository;
    private UserService userService;

    @BeforeEach
    void setUp() {
        repository = mock(UserRepository.class);
        userService = new UserService(repository, new BCryptPasswordEncoder());
    }

    @Test
    @DisplayName("register guarda la contraseña cifrada con BCrypt, nunca en texto plano")
    void registerHashesPassword() {
        when(repository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User saved = userService.register("test@example.com", "secret123");

        assertNotEquals("secret123", saved.getPassword());
        assertTrue(saved.getPassword().startsWith("$2"));
        assertTrue(new BCryptPasswordEncoder().matches("secret123", saved.getPassword()));
        assertEquals("test@example.com", saved.getEmail());
        assertTrue(saved.getRoles().contains("ROLE_USER"));
    }

    @Test
    @DisplayName("loadUserByUsername devuelve el usuario con sus roles")
    void loadUserByUsername() {
        User user = new User();
        user.setEmail("admin@example.com");
        user.setPassword("$2a$10$hashedpasswordvalue0000000000000000000000000000000000000");
        user.setRoles(List.of("ROLE_ADMIN"));
        when(repository.findByEmail("admin@example.com")).thenReturn(Optional.of(user));

        var details = userService.loadUserByUsername("admin@example.com");

        assertEquals("admin@example.com", details.getUsername());
        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    @DisplayName("loadUserByUsername lanza excepción si el email no existe")
    void loadUserNotFound() {
        when(repository.findByEmail("nadie@example.com")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class,
                () -> userService.loadUserByUsername("nadie@example.com"));
    }

    @Test
    @DisplayName("emailExists delega en el repositorio")
    void emailExists() {
        when(repository.existsByEmail("a@b.com")).thenReturn(true);
        assertTrue(userService.emailExists("a@b.com"));
        assertFalse(userService.emailExists("otro@b.com"));
    }
}
