package com.example.order;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name="customer_orders")
public class CustomerOrder {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private Long productId;
    private int quantity;
    private String customerEmail;
    @Column(precision=12,scale=2) private BigDecimal unitPrice;
    @Column(precision=12,scale=2) private BigDecimal totalAmount;
    private String status;
    private Instant createdAt=Instant.now();
    protected CustomerOrder(){}
    public CustomerOrder(Long productId,int quantity,String email,BigDecimal price){
        this.productId=productId;this.quantity=quantity;this.customerEmail=email;
        this.unitPrice=price;this.totalAmount=price.multiply(BigDecimal.valueOf(quantity));this.status="CONFIRMED";
    }
    public Long getId(){return id;} public Long getProductId(){return productId;}
    public int getQuantity(){return quantity;} public String getCustomerEmail(){return customerEmail;}
    public BigDecimal getUnitPrice(){return unitPrice;} public BigDecimal getTotalAmount(){return totalAmount;}
    public String getStatus(){return status;} public Instant getCreatedAt(){return createdAt;}
}
