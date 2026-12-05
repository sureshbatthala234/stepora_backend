package com.shoestore.dto;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class BusinessReportResponse {
    private String period;
    private BigDecimal totalRevenue;
    private Long numberOfOrders;
    private Long itemsSold;
    private Long activeUsersCount;
    private Map<String, BigDecimal> revenueByCategory;

    public BusinessReportResponse() {}

    public BusinessReportResponse(String period, BigDecimal totalRevenue, Long numberOfOrders, Long itemsSold, Map<String, BigDecimal> revenueByCategory) {
        this.period = period;
        this.totalRevenue = totalRevenue;
        this.numberOfOrders = numberOfOrders;
        this.itemsSold = itemsSold;
        this.revenueByCategory = (revenueByCategory != null) ? revenueByCategory : new HashMap<>();
    }

    public static BusinessReportResponseBuilder builder() {
        return new BusinessReportResponseBuilder();
    }

    public static class BusinessReportResponseBuilder {
        private String period;
        private BigDecimal totalRevenue;
        private Long numberOfOrders;
        private Long itemsSold;
        private Map<String, BigDecimal> revenueByCategory = new HashMap<>();

        public BusinessReportResponseBuilder period(String period) { this.period = period; return this; }
        public BusinessReportResponseBuilder totalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; return this; }
        public BusinessReportResponseBuilder numberOfOrders(Long numberOfOrders) { this.numberOfOrders = numberOfOrders; return this; }
        public BusinessReportResponseBuilder itemsSold(Long itemsSold) { this.itemsSold = itemsSold; return this; }
        public BusinessReportResponseBuilder revenueByCategory(Map<String, BigDecimal> revenueByCategory) { this.revenueByCategory = revenueByCategory; return this; }

        public BusinessReportResponse build() {
            return new BusinessReportResponse(period, totalRevenue, numberOfOrders, itemsSold, revenueByCategory);
        }
    }

    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
    public Long getNumberOfOrders() { return numberOfOrders; }
    public void setNumberOfOrders(Long numberOfOrders) { this.numberOfOrders = numberOfOrders; }
    public Long getItemsSold() { return itemsSold; }
    public void setItemsSold(Long itemsSold) { this.itemsSold = itemsSold; }
    public Long getActiveUsersCount() { return activeUsersCount; }
    public void setActiveUsersCount(Long activeUsersCount) { this.activeUsersCount = activeUsersCount; }
    public Map<String, BigDecimal> getRevenueByCategory() { return revenueByCategory; }
    public void setRevenueByCategory(Map<String, BigDecimal> revenueByCategory) { this.revenueByCategory = revenueByCategory; }
}
