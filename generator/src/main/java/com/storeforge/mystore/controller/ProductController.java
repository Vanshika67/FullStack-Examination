package com.storeforge.mystore.controller;

import com.storeforge.mystore.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProductController {

    private final ProductService products;

    public ProductController(ProductService products) {
        this.products = products;
    }

    @GetMapping("/products")
    public String list(Model model) {
        model.addAttribute("products", products.findAll());
        return "products";
    }
}
