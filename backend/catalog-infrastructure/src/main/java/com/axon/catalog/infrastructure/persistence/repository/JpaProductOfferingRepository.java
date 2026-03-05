package com.axon.catalog.infrastructure.persistence.repository;

import com.axon.catalog.infrastructure.persistence.entity.ProductOfferingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaProductOfferingRepository extends JpaRepository<ProductOfferingEntity, String> {

    List<ProductOfferingEntity> findByCatalogId(String catalogId);

    @Query("SELECT po FROM ProductOfferingEntity po JOIN po.categoryIds c WHERE c = :categoryId")
    List<ProductOfferingEntity> findByCategoryId(@Param("categoryId") String categoryId);

    List<ProductOfferingEntity> findByLifecycleStatus(String lifecycleStatus);

    List<ProductOfferingEntity> findByNameContainingIgnoreCase(String name);
}
