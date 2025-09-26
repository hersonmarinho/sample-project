package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.model.Product;
import org.example.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private static final long DEFAULT_TTL = 3600; // 1 hour in seconds

    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product,
                                               @RequestParam(defaultValue = "3600") long ttl) {
        return ResponseEntity.ok(productService.saveWithTTL(product, ttl));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable String id) {
        return productService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.findAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable String id,
                                               @RequestBody Product product,
                                               @RequestParam(defaultValue = "3600") long ttl) {
        product.setId(id);
        return ResponseEntity.ok(productService.saveWithTTL(product, ttl));
    }

    @PatchMapping("/{id}/ttl")
    public ResponseEntity<Void> updateTTL(@PathVariable String id,
                                        @RequestParam long ttl) {
        productService.updateTTL(id, ttl);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable String id) {
        productService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
