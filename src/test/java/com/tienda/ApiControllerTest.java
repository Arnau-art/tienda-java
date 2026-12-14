package com.tienda;

import com.tienda.controller.ApiController;
import com.tienda.entity.Product;
import com.tienda.service.CartService;
import com.tienda.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ApiController.class)
@WithMockUser
class ApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @MockBean
    private CartService cartService;

    @Test
    @DisplayName("GET /api/productos/{id} devuelve el producto en JSON")
    void getProductOk() throws Exception {
        Product p = new Product();
        p.setId(7L);
        p.setName("Llavero");
        p.setPhoto("llavero.jpg");
        p.setPrice(9.99);
        when(productService.getProduct(7L)).thenReturn(Optional.of(p));

        mockMvc.perform(get("/api/productos/7"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.name").value("Llavero"))
                .andExpect(jsonPath("$.photo").value("llavero.jpg"))
                .andExpect(jsonPath("$.price").value(9.99));
    }

    @Test
    @DisplayName("GET /api/productos/{id} devuelve 404 con '[]' si no existe")
    void getProductNotFound() throws Exception {
        when(productService.getProduct(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/productos/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("[]"));
    }
}
