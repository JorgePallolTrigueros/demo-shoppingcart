package com.shoppingcart.demo.service;

import java.util.Collection;
import java.util.Map;
import com.shoppingcart.demo.dao.entity.ProductEntity;

public interface ProductService {
    Map<Long, ProductEntity> catalog(Collection<Long> ids, boolean lock);
}
