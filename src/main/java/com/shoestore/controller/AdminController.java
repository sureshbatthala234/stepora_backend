package com.shoestore.controller;

import com.shoestore.dto.*;
import com.shoestore.entity.User;
import com.shoestore.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/products")
    public ResponseEntity<List<ProductResponse>> getMyProducts(@AuthenticationPrincipal User admin) {
        return ResponseEntity.ok(adminService.getAdminProducts(admin));
    }

    @PostMapping("/products/add")
    public ResponseEntity<ProductResponse> addProduct(
            @AuthenticationPrincipal User admin,
            @Valid @RequestBody AddProductRequest request) {
        return new ResponseEntity<>(adminService.addProduct(admin, request), HttpStatus.CREATED);
    }

    @PutMapping("/products/update")
    public ResponseEntity<ProductResponse> updateProduct(
            @AuthenticationPrincipal User admin,
            @Valid @RequestBody UpdateProductRequest request) {
        return ResponseEntity.ok(adminService.updateProduct(admin, request));
    }

    @DeleteMapping("/products/delete")
    public ResponseEntity<ApiResponse> softDeleteProduct(
            @AuthenticationPrincipal User admin,
            @RequestParam Integer productId) {
        return ResponseEntity.ok(adminService.softDeleteProduct(admin, productId));
    }

    @GetMapping("/orders/current")
    public ResponseEntity<List<AdminOrderResponse>> getCurrentOrders(@AuthenticationPrincipal User admin) {
        return ResponseEntity.ok(adminService.getCurrentOrders(admin));
    }

    @GetMapping("/orders/completed")
    public ResponseEntity<List<AdminOrderResponse>> getCompletedOrders(@AuthenticationPrincipal User admin) {
        return ResponseEntity.ok(adminService.getCompletedOrders(admin));
    }

    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<AdminOrderResponse> updateOrderStatus(
            @AuthenticationPrincipal User admin,
            @PathVariable String orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        return ResponseEntity.ok(adminService.updateOrderStatus(admin, orderId, request.getStatus()));
    }

    @GetMapping("/user/getbyid")
    public ResponseEntity<UserResponse> getUserById(@RequestParam Long userId) {
        return ResponseEntity.ok(adminService.getUserById(userId));
    }

    @PutMapping("/user/modify")
    public ResponseEntity<UserResponse> modifyUser(@Valid @RequestBody AdminUserModifyRequest request) {
        return ResponseEntity.ok(adminService.modifyUser(request));
    }

    @GetMapping("/business/daily")
    public ResponseEntity<BusinessReportResponse> getDailyReport(
            @AuthenticationPrincipal User admin,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        return ResponseEntity.ok(adminService.getDailyReport(admin, date));
    }

    @GetMapping("/business/monthly")
    public ResponseEntity<BusinessReportResponse> getMonthlyReport(
            @AuthenticationPrincipal User admin,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        LocalDate now = LocalDate.now();
        int y = (year != null) ? year : now.getYear();
        int m = (month != null) ? month : now.getMonthValue();
        return ResponseEntity.ok(adminService.getMonthlyReport(admin, y, m));
    }

    @GetMapping("/business/yearly")
    public ResponseEntity<BusinessReportResponse> getYearlyReport(
            @AuthenticationPrincipal User admin,
            @RequestParam(required = false) Integer year) {
        int y = (year != null) ? year : LocalDate.now().getYear();
        return ResponseEntity.ok(adminService.getYearlyReport(admin, y));
    }

    @GetMapping("/business/overall")
    public ResponseEntity<BusinessReportResponse> getOverallReport(@AuthenticationPrincipal User admin) {
        return ResponseEntity.ok(adminService.getOverallReport(admin));
    }
}
