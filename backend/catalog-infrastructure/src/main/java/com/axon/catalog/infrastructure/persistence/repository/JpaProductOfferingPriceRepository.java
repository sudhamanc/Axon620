package com.axon.catalog.infrastructure.persistence.repository;

import com.axon.catalog.infrastructure.persistence.entity.ProductOfferingPriceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaProductOfferingPriceRepository extends JpaRepository<ProductOfferingPriceEntity, String> {

    List<ProductOfferingPriceEntity> findByProductOfferingId(String productOfferingId);

    List<ProductOfferingPriceEntity> findByPriceType(String priceType);
}
