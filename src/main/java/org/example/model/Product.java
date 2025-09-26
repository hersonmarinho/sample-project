package org.example.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

@Data
@RedisHash("product")
public class Product {
    @Id
    private String id;
    private String name;
    private double price;
    private String description;
}
