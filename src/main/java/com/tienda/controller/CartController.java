package com.tienda.controller;

import com.tienda.dto.CartItem;
import com.tienda.dto.CartUpdateRequest;
import com.tienda.entity.Product;
import com.tienda.service.CartService;
import com.tienda.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final ProductService productService;
    private final CartService cart;

    public CartController(ProductService productService, CartService cart) {
        this.productService = productService;
        this.cart = cart;
    }

    @GetMapping
    public String index(Model model) {
        List<Map<String, Object>> items = new ArrayList<>();
        double totalCart = 0;

        for (Product product : productService.getFromCart(cart)) {
            int quantity = cart.getCart().getOrDefault(product.getId(), 0);
            Map<String, Object> item = Map.of(
                    "id", product.getId(),
                    "name", product.getName(),
                    "price", product.getPrice(),
                    "photo", product.getPhoto() == null ? "" : product.getPhoto(),
                    "quantity", quantity);
            totalCart += quantity * product.getPrice();
            items.add(item);
        }

        model.addAttribute("items", items);
        model.addAttribute("totalCart", totalCart);
        return "cart/index";
    }

    @PostMapping("/add")
    @ResponseBody
    public ResponseEntity<?> add(@RequestParam("id") Integer id) {
        var productOpt = productService.getProduct(id);
        if (productOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(List.of());
        }

        cart.add(id, 1);

        Product product = productOpt.get();
        int quantity = cart.getCart().getOrDefault(id, 0);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CartItem.of(product, quantity, cart.totalItems()));
    }

    @PatchMapping("/update")
    @ResponseBody
    public ResponseEntity<?> update(@RequestBody CartUpdateRequest body) {
        if (body.id() == null || body.quantity() == null) {
            return ResponseEntity.badRequest().body(List.of());
        }

        var productOpt = productService.getProduct(body.id());
        if (productOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(List.of());
        }

        cart.update(body.id(), body.quantity());

        Product product = productOpt.get();
        int quantity = cart.getCart().getOrDefault(body.id(), 0);
        return ResponseEntity.ok(CartItem.of(product, quantity, cart.totalItems()));
    }

    @DeleteMapping("/delete")
    @ResponseBody
    public ResponseEntity<?> delete(@RequestBody CartUpdateRequest body) {
        if (body.id() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "id requerido"));
        }

        cart.delete(body.id());

        // Recalculamos el total del carrito con los productos que quedan
        double totalCart = 0;
        for (Product product : productService.getFromCart(cart)) {
            int quantity = cart.getCart().getOrDefault(product.getId(), 0);
            totalCart += product.getPrice() * quantity;
        }

        return ResponseEntity.ok(Map.of(
                "totalCart", totalCart,
                "totalItems", cart.totalItems()));
    }
}
