package com.tienda.config;

import com.tienda.service.CartService;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Expone el número de artículos del carrito a todas las vistas
 * para poder mostrar el contador del navbar.
 */
@ControllerAdvice
public class GlobalModelAttributes {

    private final CartService cartService;

    public GlobalModelAttributes(CartService cartService) {
        this.cartService = cartService;
    }

    @ModelAttribute
    public void cartItemCount(Model model) {
        model.addAttribute("cartItemCount", cartService.totalItems());
    }
}
