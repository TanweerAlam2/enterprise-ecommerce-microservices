package com.example.inventory;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

@Entity
@Table(name="inventory", uniqueConstraints=@UniqueConstraint(columnNames="productId"))
public class InventoryItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotNull @Column(nullable=false,unique=true) private Long productId;
    @Min(0) private int availableQuantity;
    private Instant updatedAt=Instant.now();
    protected InventoryItem(){}
    public InventoryItem(Long productId,int quantity){this.productId=productId;this.availableQuantity=quantity;}
    public Long getId(){return id;} public Long getProductId(){return productId;}
    public int getAvailableQuantity(){return availableQuantity;} public Instant getUpdatedAt(){return updatedAt;}
    public void setAvailableQuantity(int q){this.availableQuantity=q;this.updatedAt=Instant.now();}
}
