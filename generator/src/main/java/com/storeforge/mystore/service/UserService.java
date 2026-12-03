package com.storeforge.mystore.service;

import com.storeforge.mystore.model.User;
import com.storeforge.mystore.repository.UserRepository;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository repository;
    private final PasswordHasher hasher;

    public UserService(UserRepository repository, PasswordHasher hasher) {
        this.repository = repository;
        this.hasher = hasher;
    }

    public void register(String name, String email, String password) {
        if (name.isBlank() || !email.contains("@") || password.length() < 6) {
            throw new IllegalArgumentException("Enter a name, a valid email and a password of 6+ characters");
        }
        create(name, email, password, "CUSTOMER");
    }

    public void create(String name, String email, String password, String role) {
        if (repository.findByEmail(clean(email)).isPresent()) {
            throw new IllegalArgumentException("This email is already registered");
        }
        repository.save(new User(name.trim(), clean(email), hasher.hash(password), role));
    }

    public boolean exists(String email) {
        return repository.findByEmail(clean(email)).isPresent();
    }

    public Optional<User> login(String email, String password) {
        return repository.findByEmail(clean(email))
                .filter(user -> hasher.matches(password, user.getPasswordHash()));
    }

    private String clean(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
