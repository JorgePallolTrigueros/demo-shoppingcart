package com.shoppingcart.demo.controller;

import java.util.List;

import com.shoppingcart.api.ShoppingCartApi;
import com.shoppingcart.demo.service.ShoppingCartService;
import com.shoppingcart.model.InvoiceShoppingCart;
import com.shoppingcart.model.ShoppingCartItem;
import com.shoppingcart.model.ShoppingCartItemRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
// La segunda base mantiene la ruta duplicada que usaban los clientes anteriores.
@RequestMapping({"/v1", "/v1/shopping-cart"})
public class ShoppingController implements ShoppingCartApi {
    private final ShoppingCartService service;

    public ShoppingController(ShoppingCartService service) {
        this.service = service;
    }

    @Override
    public ResponseEntity<List<ShoppingCartItem>> getAllShoppingCarts() {
        return ResponseEntity.ok(service.getAllShoppingCarts());
    }

    @Override
    public ResponseEntity<ShoppingCartItem> getShoppingCartByUserId(String userId) {
        return ResponseEntity.of(service.getShoppingCartByUserId(userId));
    }

    @Override
    public ResponseEntity<ShoppingCartItem> saveShoppingCart(String userId, ShoppingCartItemRequest request) {
        return ResponseEntity.ok(service.saveShoppingCart(userId, request));
    }

    @Override
    public ResponseEntity<InvoiceShoppingCart> buyShoppingCart(String userId) {
        return ResponseEntity.ok(service.buyShoppingCart(userId));
    }

    @Override
    public ResponseEntity<Void> deleteShoppingCartByUserId(String userId) {
        return service.deleteShoppingCartByUserId(userId)
                ? ResponseEntity.ok().build() : ResponseEntity.badRequest().build();
    }
}
