package com.tienda;

import com.tienda.service.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CartServiceTest {

    private CartService cart;

    @BeforeEach
    void setUp() {
        cart = new CartService();
    }

    @Test
    @DisplayName("add solo añade el producto si no está ya en el carrito")
    void addOnlyIfAbsent() {
        cart.add(1L, 1);
        cart.add(1L, 5); // no debe cambiar la cantidad
        assertEquals(1, cart.getCart().get(1L));
        assertEquals(1, cart.totalItems());
    }

    @Test
    @DisplayName("add añade varios productos distintos")
    void addMultiple() {
        cart.add(1L, 2);
        cart.add(2L, 3);
        assertEquals(5, cart.totalItems());
        assertEquals(2, cart.getCart().size());
    }

    @Test
    @DisplayName("update no hace nada si el producto no está en el carrito")
    void updateIgnoresUnknownProduct() {
        cart.update(99L, 4);
        assertTrue(cart.getCart().isEmpty());
    }

    @Test
    @DisplayName("update modifica la cantidad de un producto existente")
    void updateExisting() {
        cart.add(1L, 1);
        cart.update(1L, 4);
        assertEquals(4, cart.getCart().get(1L));
        assertEquals(4, cart.totalItems());
    }

    @Test
    @DisplayName("update con cantidad menor o igual a cero elimina el producto")
    void updateWithZeroRemoves() {
        cart.add(1L, 3);
        cart.update(1L, 0);
        assertFalse(cart.getCart().containsKey(1L));
        assertEquals(0, cart.totalItems());
    }

    @Test
    @DisplayName("delete elimina sin error aunque el producto no exista")
    void deleteIsSafe() {
        cart.add(1L, 2);
        cart.delete(42L); // no lanza error
        assertEquals(1, cart.getCart().size());
        cart.delete(1L);
        assertTrue(cart.getCart().isEmpty());
    }
}
