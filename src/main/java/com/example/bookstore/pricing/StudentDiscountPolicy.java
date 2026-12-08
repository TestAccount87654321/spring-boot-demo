package com.example.bookstore.pricing;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 10% off, any quantity. The percentage maths lives in the abstract
 * class, so this class is just the rule: 10% of the subtotal.
 */
@Component
public class StudentDiscountPolicy extends AbstractDiscountPolicy {

    private static final BigDecimal TEN_PERCENT = BigDecimal.valueOf(10);

    public StudentDiscountPolicy() {
        super("STUDENT");
    }

    @Override
    protected BigDecimal discountAmount(BigDecimal subtotal, int quantity) {
        return percentageOf(subtotal, TEN_PERCENT);
    }

    @Override
    public String description() {
        return "10% off for students, any quantity";
    }
}
