package com.example.bookstore.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Shared implementation for all discounts (Template Method pattern).
 * The public entry point {@link #apply} is final: it validates the
 * inputs, builds the subtotal, and subtracts the discount — the same
 * for every discount, so no subclass can skip the validation. The
 * only thing that varies is {@link #discountAmount}, which each
 * subclass defines. The class also carries the discount code, so
 * subclasses only pass it to super().
 *
 * <p>Interface vs abstract class, the interview answer: an interface
 * is a pure contract (what), an abstract class is shared behaviour
 * plus state (how, partially). Use the interface for the type the
 * rest of the code depends on, and the abstract class to avoid
 * duplicating the validation and the percentage maths in every
 * discount. A class can implement many interfaces but extend only
 * one abstract class — another reason the contract lives in the
 * interface.
 */
public abstract class AbstractDiscountPolicy implements DiscountPolicy {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final String code;

    protected AbstractDiscountPolicy(String code) {
        this.code = code;
    }

    @Override
    public String getCode() {
        return code;
    }

    /**
     * Template method: validate, subtotal, delegate to the subclass
     * for the discount amount, subtract. Final so the validation
     * cannot be bypassed by a subclass.
     */
    @Override
    public final BigDecimal apply(BigDecimal unitPrice, int quantity) {
        if (unitPrice == null) {
            throw new IllegalArgumentException("unitPrice must not be null");
        }
        if (unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("unitPrice must not be negative");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("quantity must be at least 1");
        }
        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        BigDecimal discount = discountAmount(subtotal, quantity);
        return subtotal.subtract(discount).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * The hook: how much this discount takes off a subtotal.
     * Subclasses implement only this — everything else is fixed.
     */
    protected abstract BigDecimal discountAmount(BigDecimal subtotal, int quantity);

    /** Shared maths: {@code percent}% of {@code amount}, rounded to 2dp. */
    protected BigDecimal percentageOf(BigDecimal amount, BigDecimal percent) {
        return amount.multiply(percent).divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }
}
