package com.shoppingcart.demo.repository;

import java.math.BigDecimal;

import com.shoppingcart.demo.dao.entity.ProductShoppingCartEntity;
import com.shoppingcart.demo.dao.entity.ShoppingCartItemEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(showSql = false)
@ActiveProfiles("test")
class ShoppingCartRepositoryTest {
    @Autowired EntityManager manager;

    @Test
    void quitarUnaLineaEliminaLaFilaHuerfana() {
        var cart = new ShoppingCartItemEntity();
        cart.setId("prueba");
        var line = new ProductShoppingCartEntity();
        line.setProductId(1L);
        line.setQuantity(BigDecimal.ONE);
        line.setShoppingCartEntity(cart);
        cart.getProducts().add(line);
        manager.persist(cart);
        manager.flush();
        var id = line.getId();
        assertThat(id).isNotNull();
        cart.getProducts().clear();
        manager.flush();
        manager.clear();
        assertThat(manager.find(ProductShoppingCartEntity.class, id)).isNull();
        assertThat(manager.find(ShoppingCartItemEntity.class, "prueba")).isNotNull();
    }
}
