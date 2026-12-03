package com.storeforge.mystore.model;

import java.math.BigDecimal;

public record CartLine(Long productId, String name, BigDecimal price, int quantity) {

    public BigDecimal subtotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
