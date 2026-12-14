package com.tienda;

import com.tienda.config.SecurityConfig;
import com.tienda.controller.AdminController;
import com.tienda.repository.ProductRepository;
import com.tienda.repository.TeamRepository;
import com.tienda.repository.UserRepository;
import com.tienda.service.CartService;
import com.tienda.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminController.class)
@Import(SecurityConfig.class)
class SecurityRulesTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private ProductRepository productRepository;

    @MockBean
    private TeamRepository teamRepository;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private CartService cartService;

    @Test
    @DisplayName("/admin redirige al login si no estás autenticado")
    void adminRequiresAuth() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @DisplayName("/admin devuelve 403 para un usuario sin rol ADMIN")
    @WithMockUser(roles = "USER")
    void adminForbiddenForRegularUser() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("/admin es accesible para un usuario con rol ADMIN")
    @WithMockUser(roles = "ADMIN")
    void adminOkForAdmin() throws Exception {
        when(productRepository.count()).thenReturn(0L);
        when(teamRepository.count()).thenReturn(0L);
        when(userRepository.count()).thenReturn(0L);
        when(productRepository.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk());
    }
}
