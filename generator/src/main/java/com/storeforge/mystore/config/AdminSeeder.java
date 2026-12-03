package com.storeforge.mystore.config;

import com.storeforge.mystore.service.UserService;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Creates the admin account on first start. */
@Component
public class AdminSeeder implements CommandLineRunner {

    private static final String EMAIL = "admin@store.local";

    private final UserService users;
    private final String configuredPassword;

    public AdminSeeder(UserService users, @Value("${store.admin.password:}") String configuredPassword) {
        this.users = users;
        this.configuredPassword = configuredPassword;
    }

    @Override
    public void run(String... args) {
        if (users.exists(EMAIL)) {
            return;
        }
        String password = configuredPassword;
        if (password.isBlank()) {
            password = UUID.randomUUID().toString().substring(0, 12);
            System.out.println("Admin login: " + EMAIL + " / " + password);
        }
        users.create("Admin", EMAIL, password, "ADMIN");
    }
}
