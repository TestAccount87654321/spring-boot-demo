package com.example.bookstore.pricing;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 15% off, but only when buying 5 or more — the threshold is the
 * rule that makes this discount different from Student. Below the
 * threshold it behaves exactly like NoDiscount.
 */
@Component
public class BulkDiscountPolicy extends AbstractDiscountPolicy {

    private static final BigDecimal FIFTEEN_PERCENT = BigDecimal.valueOf(15);
    private static final int MIN_QUANTITY = 5;

    public BulkDiscountPolicy() {
        super("BULK");
    }

    @Override
    protected BigDecimal discountAmount(BigDecimal subtotal, int quantity) {
        if (quantity < MIN_QUANTITY) {
            return BigDecimal.ZERO;
        }
        return percentageOf(subtotal, FIFTEEN_PERCENT);
    }

    @Override
    public String description() {
        return "15% off when buying 5 or more copies";
    }
}
