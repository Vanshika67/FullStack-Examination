package com.storeforge.mystore.controller;

import com.storeforge.mystore.model.User;
import com.storeforge.mystore.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AccountController {

    private final UserService users;

    public AccountController(UserService users) {
        this.users = users;
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam("name") String name, @RequestParam("email") String email,
                           @RequestParam("password") String password, Model model,
                           RedirectAttributes redirect) {
        try {
            users.register(name, email, password);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "register";
        }
        redirect.addFlashAttribute("message", "Registration successful. Please log in.");
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam("email") String email, @RequestParam("password") String password,
                        HttpServletRequest request, Model model) {
        Optional<User> user = users.login(email, password);
        if (user.isEmpty()) {
            model.addAttribute("error", "Wrong email or password");
            return "login";
        }
        request.getSession();
        request.changeSessionId();
        request.getSession().setAttribute("userId", user.get().getId());
        request.getSession().setAttribute("userName", user.get().getName());
        request.getSession().setAttribute("role", user.get().getRole());
        return "redirect:/";
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        request.getSession().invalidate();
        return "redirect:/";
    }
}
