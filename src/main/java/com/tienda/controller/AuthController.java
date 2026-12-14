package com.tienda.controller;

import com.tienda.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Muestra el formulario de login. Si el usuario ya está autenticado,
     * redirige al carrito (igual que el SecurityController original de Symfony).
     */
    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/cart";
        }
        return "security/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new RegisterForm("", "", ""));
        }
        return "registration/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form,
                           BindingResult bindingResult,
                           RedirectAttributes redirectAttributes) {
        if (!form.password().equals(form.confirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", "Las contraseñas no coinciden");
        }
        if (!bindingResult.hasErrors() && userService.emailExists(form.email())) {
            bindingResult.rejectValue("email", "email.exists", "Ya existe una cuenta con este email");
        }
        if (bindingResult.hasErrors()) {
            return "registration/register";
        }

        userService.register(form.email(), form.password());
        redirectAttributes.addFlashAttribute("registered", true);
        return "redirect:/login";
    }

    /**
     * Formulario de registro (equivalente a RegistrationFormType de Symfony:
     * email + contraseña con un mínimo de 6 caracteres).
     */
    public record RegisterForm(
            @NotBlank(message = "Introduce un email") @Email(message = "Introduce un email válido") String email,
            @NotBlank(message = "Introduce una contraseña") @Size(min = 6, max = 4096, message = "Mínimo 6 caracteres") String password,
            String confirmPassword) {
    }
}
