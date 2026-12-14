package com.tienda.repository;

import com.tienda.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    /**
     * Equivalente seguro (parametrizado) del getFromCart() original de Doctrine,
     * que concatenaba los ids directamente en la consulta.
     */
    List<Product> findByIdIn(List<Integer> ids);
}
