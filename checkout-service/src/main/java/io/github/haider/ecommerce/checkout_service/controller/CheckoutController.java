package io.github.haider.ecommerce.checkout_service.controller;

import io.github.haider.ecommerce.checkout_service.dto.OrderResponseDTO;
import io.github.haider.ecommerce.checkout_service.service.CheckoutService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class CheckoutController {

    @Autowired
    private CheckoutService checkoutService;

    @PostMapping()
    public ResponseEntity<OrderResponseDTO> checkout() {
        return ResponseEntity.ok(checkoutService.checkout());
    }

    @GetMapping()
    public ResponseEntity<List<OrderResponseDTO>> listOrders(){
        return ResponseEntity.ok(checkoutService.fetchOrders());
    }
}
