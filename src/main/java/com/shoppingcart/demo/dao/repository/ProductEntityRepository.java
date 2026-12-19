package com.shoppingcart.demo.dao.repository;

import java.util.Collection;
import java.util.List;
import com.shoppingcart.demo.dao.entity.ProductEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductEntityRepository extends JpaRepository<ProductEntity, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from product p where p.id in :ids order by p.id")
    List<ProductEntity> lockProducts(@Param("ids") Collection<Long> ids);
}
