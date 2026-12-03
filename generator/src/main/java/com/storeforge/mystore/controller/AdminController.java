package com.storeforge.mystore.controller;

import com.storeforge.mystore.service.OrderService;
import com.storeforge.mystore.service.ProductService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Every method first checks that the logged in user is the admin. */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final Set<String> STATUSES = Set.of("PLACED", "CONFIRMED", "PAID", "SHIPPED", "CANCELLED");

    private final ProductService products;
    private final OrderService orders;

    public AdminController(ProductService products, OrderService orders) {
        this.products = products;
        this.orders = orders;
    }

    @GetMapping
    public String dashboard(HttpSession session, Model model) {
        requireAdmin(session);
        model.addAttribute("productCount", products.findAll().size());
        model.addAttribute("orderCount", orders.findAll().size());
        return "admin/dashboard";
    }

    @GetMapping("/products")
    public String productList(HttpSession session, Model model) {
        requireAdmin(session);
        model.addAttribute("products", products.findAll());
        return "admin/products";
    }

    @PostMapping("/products")
    public String addProduct(@RequestParam("name") String name, @RequestParam("description") String description,
                             @RequestParam("price") BigDecimal price, HttpSession session,
                             RedirectAttributes redirect) {
        requireAdmin(session);
        try {
            products.add(name, description, price);
            redirect.addFlashAttribute("message", "Product added");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable("id") Long id, HttpSession session) {
        requireAdmin(session);
        products.delete(id);
        return "redirect:/admin/products";
    }

    @GetMapping("/orders")
    public String orderList(HttpSession session, Model model) {
        requireAdmin(session);
        model.addAttribute("orders", orders.findAll());
        model.addAttribute("statuses", STATUSES.stream().sorted().toList());
        return "admin/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String changeStatus(@PathVariable("id") Long id, @RequestParam("status") String status,
                               HttpSession session) {
        requireAdmin(session);
        if (STATUSES.contains(status)) {
            orders.updateStatus(id, status);
        }
        return "redirect:/admin/orders";
    }

    private void requireAdmin(HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin login required");
        }
    }
}
