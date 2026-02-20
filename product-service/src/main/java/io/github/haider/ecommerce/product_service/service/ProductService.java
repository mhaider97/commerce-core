package io.github.haider.ecommerce.product_service.service;

import io.github.haider.ecommerce.product_service.dto.*;
import io.github.haider.ecommerce.product_service.dto.*;
import io.github.haider.ecommerce.product_service.entity.Product;
import io.github.haider.ecommerce.product_service.exception.CustomException;
import io.github.haider.ecommerce.product_service.feign.ProductDetailFeignClient;
import io.github.haider.ecommerce.product_service.repository.ProductRepository;
import io.github.haider.ecommerce.product_service.utils.ValidationUtil;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductDetailFeignClient productDetailFeignClient;

    public Product addProduct(ProductDTO productDTO) {
        ValidationUtil.validate(productDTO);
        log.info("Creating product request is valid {}", productDTO);
        Product product = new Product(
                null,
                productDTO.getName(),
                productDTO.getDescription(),
                productDTO.getCategory(),
                productDTO.getBrand(),
                productDTO.getStockQuantity()
        );
        log.info("Saving the product in the database {}", product);
        return productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(Long productId) {
        Optional<Product> product = productRepository.findById(productId);
        if (product.isEmpty()) {
            log.info("Provided product does not exists {}", productId);
            throw new CustomException("Product not found with ID: " + productId);
        }

        log.info("Deleting the product from the database {}", productId);
        productRepository.deleteById(productId);

        log.info("Calling the Product detail service for deleting the product {}", productId);
        productDetailFeignClient.deleteProductDetails(productId); // Call to Product Detail Service
    }

    public Product updateProduct(Long productId, ProductDTO productDTO) {
        Optional<Product> existingProduct = productRepository.findById(productId);
        if (existingProduct.isEmpty()) {
            log.info("Product not found in the database {}", productId);
            throw new CustomException("Product not found with ID: " + productId);
        }
        Product product = existingProduct.get();
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setCategory(productDTO.getCategory());
        product.setBrand(productDTO.getBrand());
        product.setStockQuantity(productDTO.getStockQuantity());

        log.info("Updating the product in the database {}", product);
        return productRepository.save(product);
    }

    public ProductResponseDTO getProductById(Long productId) {
        Optional<Product> productOptional = productRepository.findById(productId);
        if (productOptional.isEmpty()) {
            log.info("Product does not exists {}", productId);
            throw new CustomException("Product not found with ID: " + productId);
        }
        Product product = productOptional.get();
        ProductDetailDTO productDetail = null;

        try {
            // Fetch product details from Product Detail Service
            productDetail = productDetailFeignClient.getProductDetails(productId);
        } catch (FeignException ex) {
            log.error("Downstream service could not send expected response {}", ex.getMessage());
        }

        log.info("Creating Product response DTO from product data and it's details {}", productDetail);
        // Combine basic product info with product details
        return getProductResponseDTO(product, productDetail);
    }

    public Boolean isProductExists(Long productId) {
        Optional<Product> productOptional = productRepository.findById(productId);
        log.info("Status for the product existence check {}", productOptional.isPresent());
        return productOptional.isPresent();
    }

    private static ProductResponseDTO getProductResponseDTO(Product product, ProductDetailDTO productDetail) {
        ProductResponseDTO productResponse = new ProductResponseDTO();
        productResponse.setId(product.getId());
        productResponse.setName(product.getName());
        productResponse.setDescription(product.getDescription());
        productResponse.setCategory(product.getCategory());
        productResponse.setBrand(product.getBrand());
        productResponse.setStockQuantity(product.getStockQuantity());
        productResponse.setProductDetail(productDetail);
        log.info("ProductResponseDTO created with data {}", productResponse);
        return productResponse;
    }

    public List<Product> getAllProducts() {
        log.info("Fetching all products from the database");
        return productRepository.findAll();
    }

    public StockValidationResponseDTO validateIfStockExists(StockValidationRequestDTO stockValidationRequestDTO){
        log.info("Starting validations to check if stock is available for checkout");
        StockValidationResponseDTO responseDTO = new StockValidationResponseDTO();
        List<StockItemResponseDTO> itemResponseDTOS = new ArrayList<>();
        stockValidationRequestDTO.getItems().forEach(item -> {
            StockItemResponseDTO stockItemResponseDTO = new StockItemResponseDTO();
            Optional<Product> product = productRepository.findById(item.getProductId());
            stockItemResponseDTO.setProductId(item.getProductId());
            if (product.isPresent()) {
                stockItemResponseDTO.setAvailable(product.get().getStockQuantity());
                stockItemResponseDTO.setValid(product.get().getStockQuantity() >= item.getQuantity());
            } else {
                stockItemResponseDTO.setValid(false);
                stockItemResponseDTO.setAvailable(0);
            }
            itemResponseDTOS.add(stockItemResponseDTO);
        });
        responseDTO.setItems(itemResponseDTOS);
        log.info("StockValidationResponseDTO created with data {}", responseDTO);
        return responseDTO;
    }
}
