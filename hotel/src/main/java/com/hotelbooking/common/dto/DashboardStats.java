package com.hotelbooking.common.dto;

import java.math.BigDecimal;

public class DashboardStats {
    private long totalBookings;
    private long activeHotels;
    private BigDecimal totalRevenue;

    public DashboardStats(long totalBookings, long activeHotels, BigDecimal totalRevenue) {
        this.totalBookings = totalBookings;
        this.activeHotels = activeHotels;
        this.totalRevenue = totalRevenue;
    }

    public long getTotalBookings() {
        return totalBookings;
    }

    public long getActiveHotels() {
        return activeHotels;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
}
