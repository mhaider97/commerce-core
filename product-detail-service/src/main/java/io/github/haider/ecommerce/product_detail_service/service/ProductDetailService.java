package io.github.haider.ecommerce.product_detail_service.service;

import io.github.haider.ecommerce.product_detail_service.dto.ProductDetailDTO;
import io.github.haider.ecommerce.product_detail_service.entity.ProductDetail;
import io.github.haider.ecommerce.product_detail_service.exception.AlreadyExistsException;
import io.github.haider.ecommerce.product_detail_service.exception.CustomException;
import io.github.haider.ecommerce.product_detail_service.feign.ProductFeignClient;
import io.github.haider.ecommerce.product_detail_service.repository.ProductDetailRepository;
import io.github.haider.ecommerce.product_detail_service.utils.ValidationUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class ProductDetailService {

    @Autowired
    private ProductDetailRepository productDetailRepository;

    @Autowired
    private ProductFeignClient productFeignClient;

    public ProductDetail addProductDetail(Long productId, ProductDetailDTO productDetailDTO) {
        ValidationUtil.validate(productDetailDTO);

        log.info("Input request is valid for product {}", productId);

        // Check if productId is valid
        if (!productFeignClient.isProductExists(productId)) {
            log.info("Product does not exists {}", productId);
            throw new CustomException("Invalid productId: " + productId);
        }

        Optional<ProductDetail> existingProductDetail = productDetailRepository.findById(productId);
        if (existingProductDetail.isPresent()) {
            log.info("Product details already exists {}", existingProductDetail);
            throw new AlreadyExistsException("Product detail already exists for productId: " + productId);
        }

        ProductDetail productDetail = new ProductDetail(
                productId,
                productDetailDTO.getSize(),
                productDetailDTO.getColor(),
                productDetailDTO.getPrice(),
                productDetailDTO.getMaterial(),
                productDetailDTO.getDesign()
        );

        log.info("Saving the product details to the database {}", productDetail);
        return productDetailRepository.save(productDetail);
    }

    public void deleteProductDetail(Long productId) {
        if (!productDetailRepository.existsById(productId)) {
            log.info("Product details not found {}", productId);
            throw new CustomException("Product detail not found for productId: " + productId);
        }

        log.info("Deleting the product details {}", productId);
        productDetailRepository.deleteById(productId);
    }

    public ProductDetail updateProductDetail(Long productId, ProductDetailDTO productDetailDTO) {
        Optional<ProductDetail> existingProductDetail = productDetailRepository.findById(productId);
        if (existingProductDetail.isEmpty()) {
            log.info("Product details id {} not found", productId);
            throw new CustomException("Product detail not found for productId: " + productId);
        }

        ProductDetail productDetail = existingProductDetail.get();
        productDetail.setSize(productDetailDTO.getSize());
        productDetail.setColor(productDetailDTO.getColor());
        productDetail.setPrice(productDetailDTO.getPrice());
        productDetail.setMaterial(productDetailDTO.getMaterial());
        productDetail.setDesign(productDetailDTO.getDesign());

        log.info("Updating the product details in the database {}", productDetail);
        return productDetailRepository.save(productDetail);
    }

    public ProductDetail getProductDetailById(Long productId) {
        log.info("Fetching the product details from the database {}", productId);
        return productDetailRepository.findById(productId)
                .orElseThrow(() -> new CustomException("Product detail not found for productId: " + productId));
    }
}
