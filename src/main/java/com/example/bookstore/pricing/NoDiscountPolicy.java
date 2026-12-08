package com.example.bookstore.pricing;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * The "no discount" discount. It exists so the service never needs
 * a null policy or a special case: "NONE" is just another strategy,
 * and it is the default discount code.
 */
@Component
public class NoDiscountPolicy extends AbstractDiscountPolicy {

    public NoDiscountPolicy() {
        super("NONE");
    }

    @Override
    protected BigDecimal discountAmount(BigDecimal subtotal, int quantity) {
        return BigDecimal.ZERO;
    }

    @Override
    public String description() {
        return "No discount — full price";
    }
}
