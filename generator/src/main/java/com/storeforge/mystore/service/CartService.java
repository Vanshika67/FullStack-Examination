package com.storeforge.mystore.service;

import com.storeforge.mystore.model.CartLine;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/** The cart (product ID -> quantity) is kept in the user's session. */
@Service
public class CartService {

    private final ProductService products;

    public CartService(ProductService products) {
        this.products = products;
    }

    public void add(HttpSession session, Long productId) {
        if (products.find(productId).isPresent()) {
            Map<Long, Integer> cart = cart(session);
            cart.put(productId, Math.min(99, cart.getOrDefault(productId, 0) + 1));
            session.setAttribute("cart", cart);
        }
    }

    public void remove(HttpSession session, Long productId) {
        Map<Long, Integer> cart = cart(session);
        cart.remove(productId);
        session.setAttribute("cart", cart);
    }

    public void clear(HttpSession session) {
        session.removeAttribute("cart");
    }

    public List<CartLine> lines(HttpSession session) {
        List<CartLine> lines = new ArrayList<>();
        cart(session).forEach((id, quantity) -> products.find(id).ifPresent(p ->
                lines.add(new CartLine(p.getId(), p.getName(), p.getPrice(), quantity))));
        return lines;
    }

    public BigDecimal total(List<CartLine> lines) {
        return lines.stream().map(CartLine::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @SuppressWarnings("unchecked")
    private Map<Long, Integer> cart(HttpSession session) {
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        return cart == null ? new LinkedHashMap<>() : new LinkedHashMap<>(cart);
    }
}
