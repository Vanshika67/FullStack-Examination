package com.storeforge.mystore.controller;

import com.storeforge.mystore.model.CartLine;
import com.storeforge.mystore.model.CustomerOrder;
import com.storeforge.mystore.service.CartService;
import com.storeforge.mystore.service.OrderService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class OrderController {

    private final OrderService orders;
    private final CartService cart;

    public OrderController(OrderService orders, CartService cart) {
        this.orders = orders;
        this.cart = cart;
    }

    @GetMapping("/orders")
    public String history(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        model.addAttribute("orders", orders.history(userId));
        return "orders";
    }

    @PostMapping("/orders")
    public String place(HttpSession session, RedirectAttributes redirect) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            redirect.addFlashAttribute("message", "Please log in to place your order. Your cart is saved.");
            return "redirect:/login";
        }
        List<CartLine> lines = cart.lines(session);
        if (lines.isEmpty()) {
            return "redirect:/cart";
        }
        CustomerOrder order = orders.place(userId, lines);
        cart.clear(session);
        return "redirect:/checkout/" + order.getId();
    }
}
