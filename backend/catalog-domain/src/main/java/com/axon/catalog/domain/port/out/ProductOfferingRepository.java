package com.axon.catalog.domain.port.out;

import com.axon.catalog.domain.model.ProductOffering;

import java.util.List;
import java.util.Optional;

public interface ProductOfferingRepository {
    ProductOffering save(ProductOffering offering);
    Optional<ProductOffering> findById(String id);
    List<ProductOffering> findAll();
    List<ProductOffering> findByCatalogId(String catalogId);
    List<ProductOffering> findByCategoryId(String categoryId);
    List<ProductOffering> findByLifecycleStatus(String status);
    List<ProductOffering> findByNameContaining(String name);
    void deleteById(String id);
    boolean existsById(String id);
}
