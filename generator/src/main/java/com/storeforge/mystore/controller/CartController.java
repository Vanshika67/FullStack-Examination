package com.storeforge.mystore.controller;

import com.storeforge.mystore.model.CartLine;
import com.storeforge.mystore.service.CartService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class CartController {

    private final CartService cart;

    public CartController(CartService cart) {
        this.cart = cart;
    }

    @GetMapping("/cart")
    public String view(HttpSession session, Model model) {
        List<CartLine> lines = cart.lines(session);
        model.addAttribute("lines", lines);
        model.addAttribute("total", cart.total(lines));
        return "cart";
    }

    @PostMapping("/cart/add/{id}")
    public String add(@PathVariable("id") Long id, HttpSession session) {
        cart.add(session, id);
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove/{id}")
    public String remove(@PathVariable("id") Long id, HttpSession session) {
        cart.remove(session, id);
        return "redirect:/cart";
    }
}
