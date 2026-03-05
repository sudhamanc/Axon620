package com.axon.catalog.domain.port.out;

import com.axon.catalog.domain.model.ProductCatalog;

import java.util.List;
import java.util.Optional;

public interface ProductCatalogRepository {
    ProductCatalog save(ProductCatalog catalog);
    Optional<ProductCatalog> findById(String id);
    List<ProductCatalog> findAll();
    List<ProductCatalog> findByLifecycleStatus(String status);
    void deleteById(String id);
    boolean existsById(String id);
}
