package com.example.bookstore.pricing;

import java.math.BigDecimal;

/**
 * The contract every discount must honour: given a unit price and a
 * quantity, return the total price after the discount. The interface
 * says WHAT a discount does and nothing about HOW — the service only
 * ever talks to this type, never to a concrete class, so adding a
 * new discount is a new @Component, not a change to the service
 * (Open/Closed Principle). This is the Strategy pattern: the
 * discount is the strategy, PricingService is the context that
 * picks one and runs it.
 */
public interface DiscountPolicy {

    /** The code clients pass, e.g. "STUDENT". Matched case-insensitively. */
    String getCode();

    /**
     * Total price for {@code quantity} copies at {@code unitPrice},
     * after this discount. Implementations must reject a null or
     * negative price and a quantity below 1 with
     * IllegalArgumentException.
     */
    BigDecimal apply(BigDecimal unitPrice, int quantity);

    /** Human-readable description, shown by GET /api/pricing/discounts. */
    default String description() {
        return getCode();
    }
}
