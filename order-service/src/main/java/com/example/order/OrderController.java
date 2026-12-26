package com.example.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderRepository orders;
    private final RestClient client;
    @Value("${services.product-url}") private String productUrl;
    @Value("${services.inventory-url}") private String inventoryUrl;
    public OrderController(OrderRepository orders,RestClient client){this.orders=orders;this.client=client;}

    public record OrderRequest(@NotNull Long productId,@Min(1) int quantity,@Email @NotBlank String customerEmail){}
    public record ProductResponse(Long id,String name,String description,BigDecimal price,boolean active){}

    @GetMapping public List<CustomerOrder> all(){return orders.findAll();}
    @GetMapping("/{id}") public CustomerOrder one(@PathVariable Long id){return orders.findById(id).orElseThrow(()->new IllegalArgumentException("Order not found"));}

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public CustomerOrder create(@Valid @RequestBody OrderRequest request) {
        ProductResponse product=client.get().uri(productUrl+"/api/products/{id}",request.productId())
            .retrieve().body(ProductResponse.class);
        if(product==null || !product.active())throw new IllegalArgumentException("Product is unavailable");
        client.post().uri(inventoryUrl+"/api/inventory/{id}/reserve?quantity={q}",request.productId(),request.quantity())
            .retrieve().body(Map.class);
        return orders.save(new CustomerOrder(request.productId(),request.quantity(),request.customerEmail(),product.price()));
    }
}
