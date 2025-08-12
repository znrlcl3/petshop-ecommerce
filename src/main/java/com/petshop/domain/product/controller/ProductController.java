package com.petshop.domain.product.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.petshop.domain.product.entity.Product;
import com.petshop.domain.product.repository.ProductRepository;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    @Autowired
    private ProductRepository productRepository;
    
    // 활성 상품 전체 조회
    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll(); // 삭제된 상품 제외
    }
    
    // 상품 상세 조회
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable Long id) {
        Optional<Product> product = productRepository.findById(id);
        return product.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }
    
    // 상품 생성
    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        return productRepository.save(product);
    }
    
    // 상품 수정
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product productDetails) {
        Optional<Product> optionalProduct = productRepository.findById(id);
        
        if (optionalProduct.isPresent()) {
            Product product = optionalProduct.get();
            product.setName(productDetails.getName());
            product.setPrice(productDetails.getPrice());
            product.setDescription(productDetails.getDescription());
            product.setCategory(productDetails.getCategory());
            product.setBrand(productDetails.getBrand());
            product.setStockQuantity(productDetails.getStockQuantity());
            
            return ResponseEntity.ok(productRepository.save(product));
        }
        
        return ResponseEntity.notFound().build();
    }
    
    // 상품 삭제 (Soft Delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable("id") Long id) {
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id); // Soft Delete 실행
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    // 삭제된 상품 조회 (관리자용)
    @GetMapping("/deleted")
    public List<Product> getDeletedProducts() {
    	System.out.println("test");
        return productRepository.findDeletedProducts();
    }
    
    // 상품 복구 (관리자용)
    @PutMapping("/{id}/restore")
    public ResponseEntity<Void> restoreProduct(@PathVariable Long id) {
        productRepository.restoreProduct(id);
        return ResponseEntity.ok().build();
    }
}