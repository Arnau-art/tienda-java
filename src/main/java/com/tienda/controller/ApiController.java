package com.tienda.controller;

import com.tienda.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/productos")
public class ApiController {

    private final ProductService productService;

    public ApiController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Integer id) {
        var product = productService.getProduct(id);
        if (product.isEmpty()) {
            // El original devolvía el string "[]" con 404
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("[]");
        }

        var p = product.get();
        return ResponseEntity.ok(Map.of(
                "id", p.getId(),
                "name", p.getName(),
                "photo", p.getPhoto() == null ? "" : p.getPhoto(),
                "price", p.getPrice()));
    }
}
