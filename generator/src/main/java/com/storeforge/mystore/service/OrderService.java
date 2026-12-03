package com.storeforge.mystore.service;

import com.storeforge.mystore.model.CartLine;
import com.storeforge.mystore.model.CustomerOrder;
import com.storeforge.mystore.model.OrderLine;
import com.storeforge.mystore.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    public CustomerOrder place(Long userId, List<CartLine> cart) {
        BigDecimal total = cart.stream().map(CartLine::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        List<OrderLine> lines = cart.stream()
                .map(c -> new OrderLine(c.name(), c.price(), c.quantity()))
                .toList();
        return repository.save(new CustomerOrder(userId, total, lines));
    }

    public List<CustomerOrder> history(Long userId) {
        return repository.findByUserIdOrderByIdDesc(userId);
    }

    public List<CustomerOrder> findAll() {
        return repository.findAll();
    }

    /** Returns the order only if it belongs to this user. */
    public CustomerOrder findForUser(Long orderId, Long userId) {
        return repository.findById(orderId)
                .filter(order -> order.getUserId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    public void updateStatus(Long orderId, String status) {
        CustomerOrder order = repository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        order.setStatus(status);
        repository.save(order);
    }
}
