package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.model.Product;
import org.example.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Endpoints para gerenciamento de produtos com TTL no Redis")
public class ProductController {

    private final ProductService productService;
    private static final long DEFAULT_TTL = 3600; // 1 hour in seconds

    @Operation(summary = "Criar novo produto", description = "Cria um novo produto com TTL especificado (padrão 1 hora)")
    @PostMapping
    public ResponseEntity<Product> createProduct(
            @RequestBody Product product,
            @Parameter(description = "Tempo de vida do produto em segundos")
            @RequestParam(defaultValue = "3600") long ttl) {
        return ResponseEntity.ok(productService.saveWithTTL(product, ttl));
    }

    @Operation(summary = "Buscar produto por ID")
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(
            @Parameter(description = "ID do produto")
            @PathVariable String id) {
        return productService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar todos os produtos")
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.findAll());
    }

    @Operation(summary = "Atualizar produto", description = "Atualiza um produto existente e redefine seu TTL")
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @Parameter(description = "ID do produto")
            @PathVariable String id,
            @RequestBody Product product,
            @Parameter(description = "Novo tempo de vida em segundos")
            @RequestParam(defaultValue = "3600") long ttl) {
        product.setId(id);
        return ResponseEntity.ok(productService.saveWithTTL(product, ttl));
    }

    @Operation(summary = "Atualizar TTL", description = "Atualiza apenas o tempo de vida de um produto")
    @PatchMapping("/{id}/ttl")
    public ResponseEntity<Void> updateTTL(
            @Parameter(description = "ID do produto")
            @PathVariable String id,
            @Parameter(description = "Novo tempo de vida em segundos")
            @RequestParam long ttl) {
        productService.updateTTL(id, ttl);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Deletar produto")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @Parameter(description = "ID do produto")
            @PathVariable String id) {
        productService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
