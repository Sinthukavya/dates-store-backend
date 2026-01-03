package com.example.DatesStore.controller;

import com.example.DatesStore.entity.Product;
import com.example.DatesStore.service.ProductService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:3000")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) { this.productService = productService; }

    // Admin adds product (multipart form)
    @PostMapping
    public Product addProduct(@RequestParam String name,
                              @RequestParam BigDecimal price,
                              @RequestParam String weight) throws IOException {
        return productService.addProduct(name, price, weight);
    }

    @GetMapping
    public List<Product> listAll(){
        return productService.listAll();
    }

    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id){ return productService.getById(id); }
}
