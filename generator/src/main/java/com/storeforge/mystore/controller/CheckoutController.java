package com.storeforge.mystore.controller;

import com.storeforge.mystore.service.OrderService;
import com.storeforge.mystore.service.PaymentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CheckoutController {

    private final OrderService orders;
    private final PaymentService payments;

    public CheckoutController(OrderService orders, PaymentService payments) {
        this.orders = orders;
        this.payments = payments;
    }

    @GetMapping("/checkout/{id}")
    public String checkout(@PathVariable("id") Long id, HttpSession session, Model model) {
        return show("checkout", id, session, model);
    }

    @PostMapping("/checkout/{id}/pay")
    public String pay(@PathVariable("id") Long id, @RequestParam("method") String method, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        payments.pay(orders.findForUser(id, userId), method);
        return "redirect:/checkout/" + id + "/confirmation";
    }

    @GetMapping("/checkout/{id}/confirmation")
    public String confirmation(@PathVariable("id") Long id, HttpSession session, Model model) {
        return show("confirmation", id, session, model);
    }

    private String show(String page, Long id, HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        model.addAttribute("order", orders.findForUser(id, userId));
        return page;
    }
}
