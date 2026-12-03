package com.storeforge.mystore.service;

import com.storeforge.mystore.model.Product;
import com.storeforge.mystore.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> findAll() {
        return repository.findAll();
    }

    public Optional<Product> find(Long id) {
        return repository.findById(id);
    }

    public void add(String name, String description, BigDecimal price) {
        if (name == null || name.isBlank() || price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("Enter a name and a price above zero");
        }
        repository.save(new Product(name.trim(), description, price));
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
