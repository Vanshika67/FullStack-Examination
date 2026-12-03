package com.storeforge.mystore.service;

import com.storeforge.mystore.model.CustomerOrder;
import java.util.Set;
import org.springframework.stereotype.Service;

/** Mock payment: no real payment provider and no card details. */
@Service
public class PaymentService {

    private static final Set<String> METHODS = Set.of("UPI", "CARD", "COD");

    private final OrderService orders;

    public PaymentService(OrderService orders) {
        this.orders = orders;
    }

    public void pay(CustomerOrder order, String method) {
        if (METHODS.contains(method) && "PLACED".equals(order.getStatus())) {
            orders.updateStatus(order.getId(), "COD".equals(method) ? "CONFIRMED" : "PAID");
        }
    }
}
