package com.example.product;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class Product {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotBlank @Column(nullable=false) private String name;
    @Column(length=2000) private String description;
    @NotNull @DecimalMin("0.01") @Column(nullable=false, precision=12, scale=2) private BigDecimal price;
    private boolean active=true;
    private Instant createdAt=Instant.now();
    protected Product(){}
    public Product(String name,String description,BigDecimal price,boolean active){
        this.name=name;this.description=description;this.price=price;this.active=active;
    }
    public Long getId(){return id;} public String getName(){return name;}
    public String getDescription(){return description;} public BigDecimal getPrice(){return price;}
    public boolean isActive(){return active;} public Instant getCreatedAt(){return createdAt;}
    public void update(String name,String description,BigDecimal price,boolean active){
        this.name=name;this.description=description;this.price=price;this.active=active;
    }
}
