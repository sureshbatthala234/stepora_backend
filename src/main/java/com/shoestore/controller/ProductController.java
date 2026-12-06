package com.shoestore.controller;

import com.shoestore.dto.CategoryResponse;
import com.shoestore.dto.ProductDetailResponse;
import com.shoestore.dto.ProductResponse;
import com.shoestore.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/categories")
    public ResponseEntity<List<CategoryResponse>> getCategories() {
        return ResponseEntity.ok(productService.getAllCategories());
    }

    @GetMapping("/products")
    public ResponseEntity<Page<ProductResponse>> getProducts(
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "200") int size) {
        return ResponseEntity.ok(productService.getProducts(categoryId, page, size));
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<ProductDetailResponse> getProductById(@PathVariable Integer id) {
        return ResponseEntity.ok(productService.getProductDetails(id));
    }
}
