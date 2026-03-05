package com.axon.catalog.domain.port.out;

import com.axon.catalog.domain.model.ProductOfferingPrice;

import java.util.List;
import java.util.Optional;

public interface ProductOfferingPriceRepository {
    ProductOfferingPrice save(ProductOfferingPrice price);
    Optional<ProductOfferingPrice> findById(String id);
    List<ProductOfferingPrice> findAll();
    List<ProductOfferingPrice> findByProductOfferingId(String offeringId);
    List<ProductOfferingPrice> findByPriceType(String priceType);
    void deleteById(String id);
    boolean existsById(String id);
}
