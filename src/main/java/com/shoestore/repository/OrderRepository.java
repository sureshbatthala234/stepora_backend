package com.shoestore.repository;

import com.shoestore.entity.Order;
import com.shoestore.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, String> {

    @Query("SELECT DISTINCT o FROM Order o " +
           "LEFT JOIN FETCH o.items oi " +
           "LEFT JOIN FETCH oi.product p " +
           "WHERE o.user.userId = :userId AND o.status = :status " +
           "ORDER BY o.createdAt DESC")
    List<Order> findSuccessOrdersByUserWithItems(@Param("userId") Long userId, @Param("status") OrderStatus status);

    Page<Order> findByUser_UserIdAndStatus(Long userId, OrderStatus status, Pageable pageable);

    Optional<Order> findByOrderIdAndUser_UserId(String orderId, Long userId);

    Optional<Order> findTopByUser_UserIdAndStatusOrderByCreatedAtDesc(Long userId, OrderStatus status);

    Optional<Order> findByRazorpayOrderId(String razorpayOrderId);

    @Query("SELECT DISTINCT o FROM Order o " +
           "JOIN FETCH o.user u " +
           "JOIN FETCH o.items oi " +
           "JOIN FETCH oi.product p " +
           "WHERE o.status <> com.shoestore.entity.OrderStatus.SUCCESS " +
           "AND p.createdBy.userId = :adminId " +
           "ORDER BY o.createdAt DESC")
    List<Order> findCurrentOrdersForAdmin(@Param("adminId") Long adminId);

    @Query("SELECT DISTINCT o FROM Order o " +
           "JOIN FETCH o.user u " +
           "JOIN FETCH o.items oi " +
           "JOIN FETCH oi.product p " +
           "WHERE o.status = com.shoestore.entity.OrderStatus.SUCCESS " +
           "AND p.createdBy.userId = :adminId " +
           "ORDER BY o.createdAt DESC")
    List<Order> findCompletedOrdersForAdmin(@Param("adminId") Long adminId);

    // Admin-scoped business aggregation queries for SUCCESS orders

    @Query("SELECT COALESCE(SUM(oi.totalPrice), 0) FROM OrderItem oi WHERE oi.order.status = 'SUCCESS' AND oi.product.createdBy.userId = :adminId")
    BigDecimal sumOverallRevenueByAdmin(@Param("adminId") Long adminId);

    @Query("SELECT COUNT(DISTINCT oi.order.orderId) FROM OrderItem oi WHERE oi.order.status = 'SUCCESS' AND oi.product.createdBy.userId = :adminId")
    Long countOverallOrdersByAdmin(@Param("adminId") Long adminId);

    @Query("SELECT COALESCE(SUM(oi.quantity), 0) FROM OrderItem oi WHERE oi.order.status = 'SUCCESS' AND oi.product.createdBy.userId = :adminId")
    Long sumOverallItemsSoldByAdmin(@Param("adminId") Long adminId);

    @Query("SELECT c.categoryName as categoryName, COALESCE(SUM(oi.totalPrice), 0) as revenue " +
           "FROM OrderItem oi JOIN oi.order o JOIN oi.product p JOIN p.category c " +
           "WHERE o.status = 'SUCCESS' AND p.createdBy.userId = :adminId " +
           "GROUP BY c.categoryName")
    List<CategoryRevenueProjection> getOverallCategoryRevenueByAdmin(@Param("adminId") Long adminId);

    @Query("SELECT COALESCE(SUM(oi.totalPrice), 0) FROM OrderItem oi WHERE oi.order.status = 'SUCCESS' AND oi.product.createdBy.userId = :adminId AND oi.order.createdAt >= :start AND oi.order.createdAt < :end")
    BigDecimal sumRevenueBetweenByAdmin(@Param("adminId") Long adminId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(DISTINCT oi.order.orderId) FROM OrderItem oi WHERE oi.order.status = 'SUCCESS' AND oi.product.createdBy.userId = :adminId AND oi.order.createdAt >= :start AND oi.order.createdAt < :end")
    Long countOrdersBetweenByAdmin(@Param("adminId") Long adminId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COALESCE(SUM(oi.quantity), 0) FROM OrderItem oi WHERE oi.order.status = 'SUCCESS' AND oi.product.createdBy.userId = :adminId AND oi.order.createdAt >= :start AND oi.order.createdAt < :end")
    Long sumItemsSoldBetweenByAdmin(@Param("adminId") Long adminId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT c.categoryName as categoryName, COALESCE(SUM(oi.totalPrice), 0) as revenue " +
           "FROM OrderItem oi JOIN oi.order o JOIN oi.product p JOIN p.category c " +
           "WHERE o.status = 'SUCCESS' AND p.createdBy.userId = :adminId AND o.createdAt >= :start AND o.createdAt < :end " +
           "GROUP BY c.categoryName")
    List<CategoryRevenueProjection> getCategoryRevenueBetweenByAdmin(@Param("adminId") Long adminId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // Business aggregation queries for SUCCESS orders

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status = 'SUCCESS'")
    BigDecimal sumOverallRevenue();

    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = 'SUCCESS'")
    Long countOverallOrders();

    @Query("SELECT COALESCE(SUM(oi.quantity), 0) FROM OrderItem oi WHERE oi.order.status = 'SUCCESS'")
    Long sumOverallItemsSold();

    @Query("SELECT c.categoryName as categoryName, COALESCE(SUM(oi.totalPrice), 0) as revenue " +
           "FROM OrderItem oi JOIN oi.order o JOIN oi.product p JOIN p.category c " +
           "WHERE o.status = 'SUCCESS' " +
           "GROUP BY c.categoryName")
    List<CategoryRevenueProjection> getOverallCategoryRevenue();

    // Range-based queries (daily, monthly, yearly)
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status = 'SUCCESS' AND o.createdAt >= :start AND o.createdAt < :end")
    BigDecimal sumRevenueBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = 'SUCCESS' AND o.createdAt >= :start AND o.createdAt < :end")
    Long countOrdersBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COALESCE(SUM(oi.quantity), 0) FROM OrderItem oi WHERE oi.order.status = 'SUCCESS' AND oi.order.createdAt >= :start AND oi.order.createdAt < :end")
    Long sumItemsSoldBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT c.categoryName as categoryName, COALESCE(SUM(oi.totalPrice), 0) as revenue " +
           "FROM OrderItem oi JOIN oi.order o JOIN oi.product p JOIN p.category c " +
           "WHERE o.status = 'SUCCESS' AND o.createdAt >= :start AND o.createdAt < :end " +
           "GROUP BY c.categoryName")
    List<CategoryRevenueProjection> getCategoryRevenueBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    interface CategoryRevenueProjection {
        String getCategoryName();
        BigDecimal getRevenue();
    }
}
