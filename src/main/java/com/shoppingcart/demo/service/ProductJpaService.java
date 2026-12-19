package com.shoppingcart.demo.service;

import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.shoppingcart.demo.dao.entity.ProductEntity;
import com.shoppingcart.demo.dao.repository.ProductEntityRepository;
import com.shoppingcart.demo.exception.ProductNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductJpaService implements ProductService {
    private final ProductEntityRepository products;

    @Override
    public Map<Long, ProductEntity> catalog(Collection<Long> ids, boolean lock) {
        if (ids.isEmpty()) return Map.of();
        var rows = lock ? products.lockProducts(ids) : products.findAllById(ids);
        if (rows.size() != ids.size()) throw new ProductNotFoundException("Producto inexistente");
        return rows.stream().collect(Collectors.toMap(ProductEntity::getId, Function.identity()));
    }
}
