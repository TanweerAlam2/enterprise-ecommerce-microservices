package com.example.inventory;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    private final InventoryRepository repository;
    public InventoryController(InventoryRepository repository){this.repository=repository;}
    public record StockRequest(@NotNull Long productId,@Min(0) int availableQuantity){}
    @GetMapping("/{productId}")
    public InventoryItem get(@PathVariable Long productId){return repository.findByProductId(productId).orElseThrow(()->new IllegalArgumentException("Inventory not found"));}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public InventoryItem create(@Valid @RequestBody StockRequest r){
        if(repository.findByProductId(r.productId()).isPresent())throw new IllegalArgumentException("Inventory already exists");
        return repository.save(new InventoryItem(r.productId(),r.availableQuantity()));
    }
    @PutMapping("/{productId}/adjust")
    public InventoryItem adjust(@PathVariable Long productId,@RequestParam @Min(0) int quantity){
        InventoryItem item=get(productId);item.setAvailableQuantity(quantity);return repository.save(item);
    }
    @PostMapping("/{productId}/reserve")
    public Map<String,Object> reserve(@PathVariable Long productId,@RequestParam @Min(1) int quantity){
        InventoryItem item=get(productId);
        synchronized(item) {
            if(item.getAvailableQuantity()<quantity)throw new IllegalArgumentException("Insufficient stock");
            item.setAvailableQuantity(item.getAvailableQuantity()-quantity);
            repository.save(item);
        }
        return Map.of("productId",productId,"reserved",quantity,"remaining",item.getAvailableQuantity());
    }
}
