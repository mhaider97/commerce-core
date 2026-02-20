package io.github.haider.ecommerce.checkout_service.service;

import io.github.haider.ecommerce.checkout_service.dto.*;
import io.github.haider.ecommerce.checkout_service.dto.*;
import io.github.haider.ecommerce.checkout_service.exception.CartNotFoundException;
import io.github.haider.ecommerce.checkout_service.exception.ProductNotFoundException;
import io.github.haider.ecommerce.checkout_service.feign.ProductServiceFeignClient;
import io.github.haider.ecommerce.checkout_service.model.Cart;
import io.github.haider.ecommerce.checkout_service.repository.CartRepository;
import io.github.haider.ecommerce.common_library.dto.UserResponseDTO;
import io.github.haider.ecommerce.common_library.util.UserDataHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductServiceFeignClient productServiceFeignClient;

    public CartResponseDTO addItemToCart(CartRequestDTO cartRequest) {
        // Validate if product exists
        if (!productServiceFeignClient.isProductExists(cartRequest.getProductId())) {
            log.info("Product does not exists {}", cartRequest.getProductId());
            throw new ProductNotFoundException("Invalid productId: " + cartRequest.getProductId());
        }

        UserResponseDTO user = UserDataHolder.getCurrentUser();

        Cart cart = cartRepository.findByUserId(user.getUserId());
        if (cart == null) {
            log.info("Not cart available for user {} so creating a fresh one", user.getUserId());
            cart = new Cart();
        }

        cart.setUserId(user.getUserId());

        // Check if productId already exists in the list of items
        boolean productExists = cart.getItems().stream()
                .anyMatch(item -> item.getProductId().equals(cartRequest.getProductId()));

        if (!productExists) {
            cart.getItems().add(new StockItemDTO(cartRequest.getProductId(), cartRequest.getQuantity()));
        } else {
            cart.setItems(
                    cart.getItems().stream()
                            .map(item -> item.getProductId().equals(cartRequest.getProductId())
                                    ? new StockItemDTO(item.getProductId(), item.getQuantity() + cartRequest.getQuantity())
                                    : item
                            )
                            .collect(Collectors.toList()));
        }

        log.info("Saving the cart details in the database {}", cart);

        cartRepository.save(cart);

        return convertToCartResponseDTO(cart);
    }

    public CartResponseDTO updateQuantityFromCart(QuantityUpdateDTO quantityUpdateDTO) {
        UserResponseDTO user = UserDataHolder.getCurrentUser();

        Cart cart = cartRepository.findByUserId(user.getUserId());
        if (cart == null){
            log.info("Cart not found for user {}", user.getUserId());
            throw new CartNotFoundException("Cart not found for user " + user.getUserId());
        }

        // Check if productId already exists in the list of items
        cart.setItems(
                cart.getItems().stream()
                        .map(item -> {
                            if (item.getProductId().equals(quantityUpdateDTO.getProductId())) {
                                switch (quantityUpdateDTO.getOperation().toUpperCase()) {
                                    case "INCREMENT":
                                        return new StockItemDTO(item.getProductId(), item.getQuantity() + 1);
                                    case "DECREMENT":
                                        if (item.getQuantity() - 1 > 0){
                                            return new StockItemDTO(item.getProductId(), item.getQuantity() - 1);
                                        }
                                    default:
                                        return item;
                                }
                            }
                            return item;
                        })
                        .collect(Collectors.toList()));

        log.info("Saving cart details {}", cart);
        cartRepository.save(cart);

        return convertToCartResponseDTO(cart);

    }

    public CartResponseDTO removeItemFromCart(Long productId) {
        UserResponseDTO user = UserDataHolder.getCurrentUser();
        Cart cart = cartRepository.findByUserId(user.getUserId());
        if (cart == null){
            log.info("For user {} cart not found", user.getUserId());
            throw new CartNotFoundException("Cart not found for user " + user.getUserId());
        }

        cart.getItems().removeIf(item -> item.getProductId().equals(productId));

        if (cart.getItems().isEmpty()) {
            log.info("Deleting the cart from the database {}", cart.getUserId());
            cartRepository.delete(cart);
        } else {
            log.info("Updating the quantity in the cart {}", cart.getUserId());
            cartRepository.save(cart);
        }

        return convertToCartResponseDTO(cart);
    }

    public CartResponseDTO getCart() {
        UserResponseDTO user = UserDataHolder.getCurrentUser();
        Cart cart = cartRepository.findByUserId(user.getUserId());
        if (cart == null){
            throw new CartNotFoundException("Cart not found for user " + user.getUserId());
        }

        return convertToCartResponseDTO(cart);
    }

    private CartResponseDTO convertToCartResponseDTO(Cart cart) {
        CartResponseDTO cartResponseDTO = new CartResponseDTO();
        cartResponseDTO.setUserId(cart.getUserId());

        // For each item, call the product-service to fetch product details and set in CartResponseDTO
        List<ProductResponseDTO> productResponseDTOS = cart.getItems().stream().map(item -> {
            ProductResponseDTO productResponseDTO = productServiceFeignClient.fetchProductData(item.getProductId());
            productResponseDTO.setQuantityInCart(item.getQuantity());
            return productResponseDTO;
        }).collect(Collectors.toList());

        cartResponseDTO.setItems(productResponseDTOS);
        log.info("CartResponseDTO created for response {}", cartResponseDTO);
        return cartResponseDTO;
    }
}
