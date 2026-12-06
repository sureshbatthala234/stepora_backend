package com.shoestore.repository;

import com.shoestore.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {
    Page<Product> findByIsActiveTrue(Pageable pageable);

    Page<Product> findByCategory_CategoryIdAndIsActiveTrue(Integer categoryId, Pageable pageable);

    Optional<Product> findByProductIdAndIsActiveTrue(Integer productId);

    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.category WHERE p.createdBy.userId = :adminId AND p.isActive = true ORDER BY p.createdAt DESC")
    java.util.List<Product> findActiveByAdminId(@Param("adminId") Long adminId);

    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.images WHERE p.productId = :id")
    Optional<Product> findByIdWithImages(@Param("id") Integer id);

    boolean existsByNameIgnoreCase(String name);

    @Query("SELECT LOWER(p.name) FROM Product p")
    java.util.Set<String> findAllNamesLowerCase();
}
