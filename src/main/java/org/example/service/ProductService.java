package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.model.Product;
import org.example.repository.ProductRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    public Product saveWithTTL(Product product, long ttlInSeconds) {
        Product savedProduct = productRepository.save(product);
        redisTemplate.expire("product:" + savedProduct.getId(), ttlInSeconds, TimeUnit.SECONDS);
        return savedProduct;
    }

    public Optional<Product> findById(String id) {
        return productRepository.findById(id);
    }

    public List<Product> findAll() {
        List<Product> products = new ArrayList<>();
        productRepository.findAll().forEach(products::add);
        return products;
    }

    public void deleteById(String id) {
        productRepository.deleteById(id);
    }

    public void updateTTL(String id, long ttlInSeconds) {
        redisTemplate.expire("product:" + id, ttlInSeconds, TimeUnit.SECONDS);
    }
}
