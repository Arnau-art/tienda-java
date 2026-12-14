package com.tienda.dto;

/**
 * Cuerpo JSON de las peticiones PATCH /cart/update y DELETE /cart/delete.
 */
public record CartUpdateRequest(Integer id, Integer quantity) {
}
