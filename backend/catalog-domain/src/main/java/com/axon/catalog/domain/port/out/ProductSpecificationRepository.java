package com.axon.catalog.domain.port.out;

import com.axon.catalog.domain.model.ProductSpecification;

import java.util.List;
import java.util.Optional;

public interface ProductSpecificationRepository {
    ProductSpecification save(ProductSpecification spec);
    Optional<ProductSpecification> findById(String id);
    List<ProductSpecification> findAll();
    List<ProductSpecification> findByProductType(String productType);
    List<ProductSpecification> findByLifecycleStatus(String status);
    void deleteById(String id);
    boolean existsById(String id);
}
