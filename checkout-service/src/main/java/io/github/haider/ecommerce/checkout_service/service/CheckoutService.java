package io.github.haider.ecommerce.checkout_service.service;

import io.github.haider.ecommerce.checkout_service.dto.*;
import io.github.haider.ecommerce.checkout_service.dto.*;
import io.github.haider.ecommerce.checkout_service.exception.CartNotFoundException;
import io.github.haider.ecommerce.checkout_service.exception.StockValidationException;
import io.github.haider.ecommerce.checkout_service.feign.ProductDetailServiceFeignClient;
import io.github.haider.ecommerce.checkout_service.feign.ProductServiceFeignClient;
import io.github.haider.ecommerce.checkout_service.model.Cart;
import io.github.haider.ecommerce.checkout_service.model.Order;
import io.github.haider.ecommerce.checkout_service.repository.CartRepository;
import io.github.haider.ecommerce.checkout_service.repository.OrderRepository;
import io.github.haider.ecommerce.common_library.dto.UserResponseDTO;
import io.github.haider.ecommerce.common_library.util.UserDataHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class CheckoutService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductServiceFeignClient productServiceFeignClient;

    @Autowired
    private ProductDetailServiceFeignClient productDetailServiceFeignClient;

    public OrderResponseDTO checkout() {
        UserResponseDTO user = UserDataHolder.getCurrentUser();

        Cart cart = cartRepository.findByUserId(user.getUserId());
        if (cart == null){
            log.info("Cart not found for user {}", user.getUserId());
            throw new CartNotFoundException("Cart not found for user " + user.getUserId());
        }

        List<StockItemDTO> items = cart.getItems();
        this.validateStock(items);

        log.info("Stock validation passed");

        // Create order
        Order order = new Order();
        order.setUserId(user.getUserId());
        order.setProducts(new ArrayList<>(items));
        order.setTotalAmount(this.calculateTotalAmount(items));

        log.info("Creating the order {}", order);
        orderRepository.save(order);

        log.info("Deleting the cart {}", cart);
        cartRepository.delete(cart);

        return convertToOrderResponseDTO(order);
    }

    private double calculateTotalAmount(List<StockItemDTO> items){
        // Fetch product details and calculate total
        double totalAmount = 0;
        for (StockItemDTO item : items) {
            ProductDetailResponseDTO productDetail = productDetailServiceFeignClient.getProductDetail(item.getProductId());
            totalAmount = totalAmount + (productDetail.getPrice() * item.getQuantity());
        }

        log.info("Total amount created for the orders {}", totalAmount);
        return totalAmount;
    }

    private void validateStock(List<StockItemDTO> items){
        // Validate stock
        StockValidationRequestDTO stockRequest = new StockValidationRequestDTO();
        stockRequest.setItems(items);
        StockValidationResponseDTO validationResponseDTO = productServiceFeignClient.validateStock(stockRequest);
        List<StockItemResponseDTO> validationErrors = validationResponseDTO.getItems().stream().filter(item -> !item.getValid()).toList();
        if (!validationErrors.isEmpty()) {
            log.info("We don't have enough stock to process order");
            throw new StockValidationException("Stock is not valid", validationErrors);
        }

        log.info("We have enough stock to process order");
    }

    private OrderResponseDTO convertToOrderResponseDTO(Order order) {
        OrderResponseDTO orderResponseDTO = new OrderResponseDTO();
        orderResponseDTO.setOrderId(order.getOrderId());
        orderResponseDTO.setUserId(order.getUserId());
        orderResponseDTO.setTotalAmount(order.getTotalAmount());
        orderResponseDTO.setProducts(order.getProducts());
        log.info("OrderResponseDTO created {}", orderResponseDTO);
        return orderResponseDTO;
    }

    public List<OrderResponseDTO> fetchOrders(){
        UserResponseDTO user = UserDataHolder.getCurrentUser();
        log.info("Fetching the list of orders for user {}", user.getUserId());
        List<OrderResponseDTO> orderResponseDTOS = new ArrayList<>();
        List<Order> orders = orderRepository.findByUserId(user.getUserId());
        orders.forEach(order -> orderResponseDTOS.add(this.convertToOrderResponseDTO(order)));
        return orderResponseDTOS;
    }
}
