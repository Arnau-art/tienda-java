package com.tienda.dto;

import com.tienda.entity.Product;

/**
 * Representación JSON de un producto en el carrito.
 * Mantiene la misma estructura que devolvía el proyecto PHP:
 * {id, name, photo, price, quantity, totalItems}
 */
public record CartItem(Integer id, String name, String photo, Double price, Integer quantity, Integer totalItems) {

    public static CartItem of(Product product, Integer quantity, Integer totalItems) {
        return new CartItem(
                product.getId(),
                product.getName(),
                product.getPhoto(),
                product.getPrice(),
                quantity,
                totalItems);
    }
}
