package com.example.bookstore.dto;

import java.math.BigDecimal;

/**
 * Aggregated dashboard figures. Immutable record — safe to share
 * across threads without any synchronisation.
 */
public record DashboardResponse(
        long bookCount,
        long authorCount,
        BigDecimal totalPrice,
        String mostExpensiveTitle
) {
}
