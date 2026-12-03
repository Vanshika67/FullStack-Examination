package com.storeforge.mystore.model;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

/** Name and price are copied, so old orders do not change when products change. */
@Embeddable
public class OrderLine {

    private String productName;
    private BigDecimal price;
    private int quantity;

    protected OrderLine() {
    }

    public OrderLine(String productName, BigDecimal price, int quantity) {
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }
}
