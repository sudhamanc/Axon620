package com.axon.catalog.infrastructure.persistence.repository;

import com.axon.catalog.infrastructure.persistence.entity.ProductCatalogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaProductCatalogRepository extends JpaRepository<ProductCatalogEntity, String> {

    List<ProductCatalogEntity> findByLifecycleStatus(String lifecycleStatus);
}
