package com.shoestore.repository;

import com.shoestore.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Integer> {
    @Query("SELECT c FROM CartItem c JOIN FETCH c.product p LEFT JOIN FETCH p.images WHERE c.user.userId = :userId")
    List<CartItem> findByUserIdWithProduct(@Param("userId") Long userId);

    Optional<CartItem> findByUser_UserIdAndProduct_ProductIdAndSize(Long userId, Integer productId, String size);

    @Query("SELECT COALESCE(SUM(c.quantity), 0) FROM CartItem c WHERE c.user.userId = :userId")
    Integer countTotalItemsByUserId(@Param("userId") Long userId);

    void deleteByUser_UserId(Long userId);
}
