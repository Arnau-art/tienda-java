package com.tienda.service;

import com.tienda.entity.Product;
import com.tienda.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> getProducts() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    public Optional<Product> getProduct(Integer id) {
        return repository.findById(id);
    }

    public List<Product> getFromCart(CartService cartService) {
        List<Integer> ids = List.copyOf(cartService.getCart().keySet());
        if (ids.isEmpty()) {
            return List.of();
        }
        return repository.findByIdIn(ids);
    }

    @Transactional
    public Product save(Product product) {
        return repository.save(product);
    }

    @Transactional
    public void delete(Integer id) {
        repository.deleteById(id);
    }
}
