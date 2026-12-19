package com.shoppingcart.demo.handler;

import com.shoppingcart.demo.exception.*;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class CustomErrorHandler {
    @ExceptionHandler({DuplicatedProductIdsException.class, ShoppingCartInvalidProductsException.class,
            ConstraintViolationException.class, ProductNotFoundException.class, ShoppingCartNotFoundException.class})
    public ResponseEntity<ErrorResponse> badRequest(RuntimeException error) {
        String message = "Indica productos válidos y cantidades enteras positivas.";
        if (error instanceof DuplicatedProductIdsException) message = "No repitas un producto en el carrito.";
        if (error instanceof ProductNotFoundException) message = "Algún producto no existe.";
        if (error instanceof ShoppingCartNotFoundException) message = "El carrito no existe.";
        return ResponseEntity.badRequest().body(new ErrorResponse(message, 400));
    }

    @ExceptionHandler({InsufficientStockException.class, ConcurrencyFailureException.class,
            DataIntegrityViolationException.class})
    public ResponseEntity<ErrorResponse> conflict() {
        return ResponseEntity.status(409).body(new ErrorResponse("Revisa el carrito y las existencias disponibles.", 409));
    }
}
