package com.petshop.domain.product.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "products")
@SQLDelete(sql = "UPDATE products SET deleted_at = NOW() WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
@Getter @Setter @NoArgsConstructor
//@EntityListeners(AuditingEntityListener.class)
public class Product {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String name;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProductStatus status = ProductStatus.ACTIVE;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProductCategory category;
    
    @Column(length = 100)
    private String brand;
    
    @Column(nullable = false)
    private Integer stockQuantity = 0;
    
    private String imageUrl;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PetType petType;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private AgeGroup ageGroup;
    
    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
    
    private LocalDateTime deletedAt;
    
    public enum ProductStatus {
        ACTIVE, INACTIVE, OUT_OF_STOCK, DISCONTINUED
    }
    
    public enum ProductCategory {
        FOOD, SNACK, TOY, ACCESSORY, MEDICINE, GROOMING, BEDDING, CLOTHING
    }
    
    public enum PetType {
        DOG, CAT, BIRD, FISH, REPTILE, SMALL_ANIMAL, ALL
    }
    
    public enum AgeGroup {
        PUPPY, ADULT, SENIOR, ALL_AGES
    }
}