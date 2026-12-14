package com.tienda;

import com.tienda.controller.CartController;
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

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
@WithMockUser
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @MockBean
    private CartService cartService;

    private Product product(long id, String name, double price) {
        Product p = new Product();
        p.setId(id);
        p.setName(name);
        p.setPhoto(name + ".jpg");
        p.setPrice(price);
        return p;
    }

    @Test
    @DisplayName("POST /cart/add añade un producto y devuelve 201 con el item y el total")
    void addOk() throws Exception {
        when(productService.getProduct(1L)).thenReturn(Optional.of(product(1L, "Oguri", 12.5)));
        when(cartService.getCart()).thenReturn(Map.of(1L, 1));
        when(cartService.totalItems()).thenReturn(1);

        mockMvc.perform(post("/cart/add").param("id", "1").with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Oguri"))
                .andExpect(jsonPath("$.quantity").value(1))
                .andExpect(jsonPath("$.totalItems").value(1));

        verify(cartService).add(1L, 1);
    }

    @Test
    @DisplayName("POST /cart/add devuelve 404 si el producto no existe")
    void addNotFound() throws Exception {
        when(productService.getProduct(99L)).thenReturn(Optional.empty());

        mockMvc.perform(post("/cart/add").param("id", "99").with(csrf()))
                .andExpect(status().isNotFound());

        verify(cartService, never()).add(anyLong(), anyInt());
    }

    @Test
    @DisplayName("PATCH /cart/update actualiza la cantidad")
    void updateOk() throws Exception {
        when(productService.getProduct(2L)).thenReturn(Optional.of(product(2L, "Llavero", 5.0)));
        when(cartService.getCart()).thenReturn(Map.of(2L, 3));
        when(cartService.totalItems()).thenReturn(3);

        mockMvc.perform(patch("/cart/update")
                        .with(csrf())
                        .contentType("application/json")
                        .content("{\"id\": 2, \"quantity\": 3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(3))
                .andExpect(jsonPath("$.totalItems").value(3));

        verify(cartService).update(2L, 3);
    }

    @Test
    @DisplayName("PATCH /cart/update devuelve 404 si el producto no existe")
    void updateNotFound() throws Exception {
        when(productService.getProduct(50L)).thenReturn(Optional.empty());

        mockMvc.perform(patch("/cart/update")
                        .with(csrf())
                        .contentType("application/json")
                        .content("{\"id\": 50, \"quantity\": 2}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /cart/delete elimina y devuelve los totales recalculados")
    void deleteOk() throws Exception {
        Product p = product(3L, "Cama", 30.0);
        when(cartService.getCart()).thenReturn(Map.of(3L, 2));
        when(productService.getFromCart(cartService)).thenReturn(List.of(p));
        when(cartService.totalItems()).thenReturn(2);

        mockMvc.perform(delete("/cart/delete")
                        .with(csrf())
                        .contentType("application/json")
                        .content("{\"id\": 3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCart").value(60.0))
                .andExpect(jsonPath("$.totalItems").value(2));

        verify(cartService).delete(3L);
    }
}
