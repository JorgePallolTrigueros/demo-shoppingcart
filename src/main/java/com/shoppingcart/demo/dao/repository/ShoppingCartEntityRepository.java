package com.shoppingcart.demo.dao.repository;

import java.util.Optional;
import com.shoppingcart.demo.dao.entity.ShoppingCartItemEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShoppingCartEntityRepository extends JpaRepository<ShoppingCartItemEntity, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from shopping_cart c where c.id = :id")
    Optional<ShoppingCartItemEntity> lockCart(@Param("id") String id);
}
