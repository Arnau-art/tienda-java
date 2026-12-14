package com.tienda.service;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Carrito de la compra almacenado en sesión HTTP.
 * Equivalente al CartService original de Symfony (clave de sesión "_cart").
 * Una instancia distinta existe por cada sesión de usuario.
 */
@Component
@SessionScope
public class CartService {

    private static final String KEY = "_cart";

    private final Map<Integer, Integer> cart = new LinkedHashMap<>();

    public Map<Integer, Integer> getCart() {
        return Collections.unmodifiableMap(cart);
    }

    /**
     * Solo añade si el producto no está ya en el carrito (mismo comportamiento que el original).
     */
    public void add(Integer id, int quantity) {
        cart.putIfAbsent(id, quantity);
    }

    public void update(Integer id, int quantity) {
        // Solo actualizamos si el producto ya está en el carrito
        if (!cart.containsKey(id)) {
            return;
        }
        if (quantity <= 0) {
            cart.remove(id);
        } else {
            cart.put(id, quantity);
        }
    }

    public void delete(Integer id) {
        // Si no existe, remove() no hace nada ni lanza error
        cart.remove(id);
    }

    public int totalItems() {
        return cart.values().stream().mapToInt(Integer::intValue).sum();
    }
}
