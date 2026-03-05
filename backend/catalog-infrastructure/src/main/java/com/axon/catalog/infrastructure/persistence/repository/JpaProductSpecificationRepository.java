package com.axon.catalog.infrastructure.persistence.repository;

import com.axon.catalog.infrastructure.persistence.entity.ProductSpecificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaProductSpecificationRepository extends JpaRepository<ProductSpecificationEntity, String> {

    List<ProductSpecificationEntity> findByProductType(String productType);

    List<ProductSpecificationEntity> findByLifecycleStatus(String lifecycleStatus);
}
