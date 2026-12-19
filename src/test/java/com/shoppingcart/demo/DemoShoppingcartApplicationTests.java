package com.shoppingcart.demo;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:invalid:ignored")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DemoShoppingcartApplicationTests {
    private static final String API = "/v1/shopping-cart";
    private static final String USER = API + "/visitante@example.org";
    private static final String BUY = USER + "/buy";
    private static final String CART = """
            {"products":[{"id":1,"quantity":1},{"id":2,"quantity":2},{"id":3,"quantity":1}]}
            """;
    @Autowired MockMvc api;
    @Autowired JdbcTemplate db;

    @BeforeEach
    void reset() {
        db.update("delete from invoice_product");
        db.update("delete from invoice");
        db.update("delete from product_shopping_cart");
        db.update("delete from shopping_cart");
        db.update("update product set quantity = 10, price = 60 where id = 1");
        db.update("update product set quantity = 12 where id = 2");
        db.update("update product set quantity = 4 where id = 3");
    }

    private ResultActions save(String path, String json) throws Exception {
        return api.perform(post(path).contentType(APPLICATION_JSON).content(json));
    }

    private String units(int quantity) {
        return "{\"products\":[{\"id\":1,\"quantity\":" + quantity + "}]}";
    }

    private void stock(long id, int quantity) {
        var actual = db.queryForObject("select quantity from product where id = ?", BigDecimal.class, id);
        assertThat(actual).isEqualByComparingTo(BigDecimal.valueOf(quantity));
    }

    @Test
    void elModoLocalIgnoraLasConexionesHeredadas() throws Exception {
        try (var connection = db.getDataSource().getConnection()) {
            assertThat(connection.getMetaData().getURL()).startsWith("jdbc:h2:mem:");
        }
    }

    @Test
    void elContratoPublicaLasRutasConUnSoloPrefijo() throws Exception {
        api.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/v1/shopping-cart'].get").exists())
                .andExpect(jsonPath("$.paths['/v1/shopping-cart/{userId}'].post").exists())
                .andExpect(jsonPath("$.paths['/v1/shopping-cart/{userId}/buy'].post").exists());
    }

    @Test
    void guardarListarYComprarUsanLasUnidadesPedidas() throws Exception {
        save(USER, CART).andExpect(status().isOk()).andExpect(jsonPath("$.subtotal").value(420.0));
        api.perform(get(API)).andExpect(status().isOk()).andExpect(jsonPath("$[0].subtotal").value(420.0));
        api.perform(get(USER)).andExpect(status().isOk()).andExpect(jsonPath("$.subtotal").value(420.0));
        stock(2, 12);
        api.perform(post(BUY)).andExpect(status().isOk())
                .andExpect(jsonPath("$.subtotal").value(420.0))
                .andExpect(jsonPath("$.tax").value(0.21))
                .andExpect(jsonPath("$.totalTax").value(88.20))
                .andExpect(jsonPath("$.total").value(508.20))
                .andExpect(jsonPath("$.products.length()").value(3));
        stock(1, 9);
        stock(2, 10);
        stock(3, 3);
        api.perform(get(USER)).andExpect(status().isNotFound());
        api.perform(post(BUY)).andExpect(status().isBadRequest());
        assertThat(db.queryForObject("select count(*) from invoice", Integer.class)).isOne();
        assertThat(db.queryForObject("select total from invoice", BigDecimal.class)).isEqualByComparingTo("508.20");
    }

    @Test
    void reemplazarYBorrarRespetaStockYRetiraLineasHuerfanas() throws Exception {
        save(USER, CART).andExpect(status().isOk());
        save(USER, units(10)).andExpect(status().isOk()).andExpect(jsonPath("$.subtotal").value(600.0));
        save(USER, units(10)).andExpect(status().isOk());
        stock(1, 10);
        stock(2, 12);
        assertThat(db.queryForObject("select count(*) from product_shopping_cart", Integer.class)).isOne();
        api.perform(delete(USER)).andExpect(status().isOk());
        stock(1, 10);
        assertThat(db.queryForObject("select count(*) from product_shopping_cart", Integer.class)).isZero();
        api.perform(delete(USER)).andExpect(status().isBadRequest());
    }

    @Test
    void cantidadesErroneasNoBorranElCarrito() throws Exception {
        save(USER, units(2)).andExpect(status().isOk());
        for (String invalid : List.of("{}", "{\"products\":[]}", "{\"products\":[null]}", units(0), units(-1),
                units(2).replace(":2}", ":1.5}"), units(2).replace(":2}", ":2147483648}"),
                units(2).replace("\"id\":1", "\"id\":1.5"),
                CART.replace("\"id\":3", "\"id\":2"), CART.replace("\"id\":3", "\"id\":99"))) {
            save(USER, invalid).andExpect(status().isBadRequest());
        }
        save(USER, CART.replace("\"quantity\":2", "\"quantity\":100")).andExpect(status().isConflict());
        stock(1, 10);
        stock(2, 12);
        api.perform(get(USER)).andExpect(jsonPath("$.subtotal").value(120.0));
    }

    @Test
    void dosFacturasConElMismoProductoNoSePisan() throws Exception {
        db.update("update product set price = 1.50 where id = 1");
        for (int i = 0; i < 2; i++) {
            save(USER, units(1)).andExpect(status().isOk());
            api.perform(post(BUY)).andExpect(status().isOk()).andExpect(jsonPath("$.totalTax").value(0.32))
                    .andExpect(jsonPath("$.total").value(1.82)).andExpect(jsonPath("$.products[0].id").value(1));
        }
        assertThat(db.queryForObject("select count(*) from invoice_product where product_id = 1", Integer.class)).isEqualTo(2);
        stock(1, 8);
    }

    @Test
    void unaCompraConcurrenteSoloSeConfirmaUnaVez() throws Exception {
        save(USER, units(10)).andExpect(status().isOk());
        var pool = Executors.newFixedThreadPool(2);
        try {
            var start = new CountDownLatch(1);
            java.util.concurrent.Callable<Integer> buy = () -> {
                start.await();
                return api.perform(post(BUY)).andReturn().getResponse().getStatus();
            };
            var first = pool.submit(buy);
            var second = pool.submit(buy);
            start.countDown();
            assertThat(List.of(first.get(8, TimeUnit.SECONDS), second.get(8, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(200, 400);
        } finally {
            pool.shutdownNow();
        }
        stock(1, 0);
        assertThat(db.queryForObject("select count(*) from invoice", Integer.class)).isOne();
    }

    @Test
    void laRutaAnteriorSigueDisponible() throws Exception {
        save(API + "/shopping-cart/prueba", units(3)).andExpect(status().isOk());
        api.perform(get(API + "/prueba")).andExpect(status().isOk()).andExpect(jsonPath("$.subtotal").value(180.0));
    }

    @Test
    void comprarRevisaLasExistenciasAunqueElCarritoSeGuardoAntes() throws Exception {
        save(USER, units(10)).andExpect(status().isOk());
        save(API + "/otro", units(1)).andExpect(status().isOk());
        api.perform(post(BUY)).andExpect(status().isOk());
        api.perform(post(API + "/otro/buy")).andExpect(status().isConflict());
        api.perform(get(API + "/otro")).andExpect(status().isOk());
        stock(1, 0);
        assertThat(db.queryForObject("select count(*) from invoice", Integer.class)).isOne();
    }
}
