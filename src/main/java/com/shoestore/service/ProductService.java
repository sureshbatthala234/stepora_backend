package com.shoestore.service;

import com.shoestore.dto.CategoryResponse;
import com.shoestore.dto.ProductDetailResponse;
import com.shoestore.dto.ProductResponse;
import com.shoestore.entity.Category;
import com.shoestore.entity.Product;
import com.shoestore.entity.ProductImage;
import com.shoestore.exception.ResourceNotFoundException;
import com.shoestore.repository.CategoryRepository;
import com.shoestore.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll(Sort.by("categoryName")).stream()
                .map(c -> CategoryResponse.builder()
                        .categoryId(c.getCategoryId())
                        .categoryName(c.getCategoryName())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProducts(Integer categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Product> productPage;

        if (categoryId != null && categoryId > 0) {
            productPage = productRepository.findByCategory_CategoryIdAndIsActiveTrue(categoryId, pageable);
        } else {
            productPage = productRepository.findByIsActiveTrue(pageable);
        }

        return productPage.map(this::toProductResponse);
    }

    @Transactional(readOnly = true)
    public ProductDetailResponse getProductDetails(Integer productId) {
        Product product = productRepository.findByIdWithImages(productId)
                .filter(Product::getIsActive)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        List<String> imageUrls = product.getImages().stream()
                .map(ProductImage::getImageUrl)
                .collect(Collectors.toList());

        return ProductDetailResponse.builder()
                .id(product.getProductId())
                .name(product.getName())
                .brand(product.getBrand())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .categoryId(product.getCategory() != null ? product.getCategory().getCategoryId() : null)
                .categoryName(product.getCategory() != null ? product.getCategory().getCategoryName() : null)
                .images(imageUrls)
                .build();
    }

    public ProductResponse toProductResponse(Product product) {
        String firstImage = "";
        if (product.getImages() != null && !product.getImages().isEmpty()) {
            firstImage = product.getImages().get(0).getImageUrl();
        }

        return ProductResponse.builder()
                .id(product.getProductId())
                .name(product.getName())
                .brand(product.getBrand())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .firstImage(firstImage)
                .categoryName(product.getCategory() != null ? product.getCategory().getCategoryName() : "")
                .categoryId(product.getCategory() != null ? product.getCategory().getCategoryId() : null)
                .build();
    }
}
