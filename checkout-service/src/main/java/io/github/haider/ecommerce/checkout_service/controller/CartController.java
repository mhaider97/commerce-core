package io.github.haider.ecommerce.checkout_service.controller;

import io.github.haider.ecommerce.checkout_service.dto.CartRequestDTO;
import io.github.haider.ecommerce.checkout_service.dto.CartResponseDTO;
import io.github.haider.ecommerce.checkout_service.dto.QuantityUpdateDTO;
import io.github.haider.ecommerce.checkout_service.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/carts")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping("/add")
    public ResponseEntity<CartResponseDTO> addItem(@RequestBody CartRequestDTO cartRequest) {
        return ResponseEntity.ok(cartService.addItemToCart(cartRequest));
    }

    @PostMapping("/remove/{productId}")
    public ResponseEntity<CartResponseDTO> removeItem(@PathVariable Long productId) {
        return ResponseEntity.ok(cartService.removeItemFromCart(productId));
    }

    @PostMapping("/update")
    public ResponseEntity<CartResponseDTO> updateQuantity(@RequestBody QuantityUpdateDTO quantityUpdateDTO){
        return ResponseEntity.ok(cartService.updateQuantityFromCart(quantityUpdateDTO));
    }

    @GetMapping("")
    public ResponseEntity<CartResponseDTO> getCart() {
        return ResponseEntity.ok(cartService.getCart());
    }
}
