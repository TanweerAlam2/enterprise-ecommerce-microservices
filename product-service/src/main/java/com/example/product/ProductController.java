package com.example.product;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductRepository repository;
    public ProductController(ProductRepository repository){this.repository=repository;}
    public record ProductRequest(@NotBlank String name,String description,
                                 @NotNull @DecimalMin("0.01") BigDecimal price,boolean active){}
    @GetMapping public List<Product> all(){return repository.findAll();}
    @GetMapping("/{id}") public Product one(@PathVariable Long id){return repository.findById(id).orElseThrow(()->new IllegalArgumentException("Product not found"));}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Product create(@Valid @RequestBody ProductRequest r){return repository.save(new Product(r.name(),r.description(),r.price(),r.active()));}
    @PutMapping("/{id}") public Product update(@PathVariable Long id,@Valid @RequestBody ProductRequest r){
        Product p=one(id);p.update(r.name(),r.description(),r.price(),r.active());return repository.save(p);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id){if(!repository.existsById(id))throw new IllegalArgumentException("Product not found");repository.deleteById(id);}
}
