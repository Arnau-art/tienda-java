package com.tienda.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user", uniqueConstraints = @UniqueConstraint(name = "UNIQ_IDENTIFIER_EMAIL", columnNames = "email"))
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 180)
    private String email;

    /**
     * Se guarda en el mismo formato JSON que usaba Doctrine/Symfony (p. ej. ["ROLE_ADMIN"])
     * para mantener la compatibilidad con la base de datos original.
     */
    @Column(nullable = false, columnDefinition = "json")
    private String roles = "[]";

    @Column(nullable = false, length = 255)
    private String password;

    public User() {
    }

    public Integer getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRolesJson() {
        return roles;
    }

    /**
     * Garantiza que todo usuario tiene al menos ROLE_USER, igual que el User original de Symfony.
     */
    public List<String> getRoles() {
        List<String> result = parseRoles(this.roles);
        if (!result.contains("ROLE_USER")) {
            result.add("ROLE_USER");
        }
        return result;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles == null ? "[]" : roles.toString().replace(" ", "");
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    private static List<String> parseRoles(String json) {
        List<String> result = new ArrayList<>();
        if (json == null || json.isBlank() || json.equals("[]")) {
            return result;
        }
        // Formato Doctrine: ["ROLE_ADMIN","ROLE_USER"] (JSON array de strings)
        String cleaned = json.replace("[", "").replace("]", "").replace("\"", "").trim();
        if (cleaned.isEmpty()) {
            return result;
        }
        for (String role : cleaned.split(",")) {
            String trimmed = role.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }
}
