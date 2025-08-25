package com.petshop.domain.product.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products", indexes = {
    @Index(name = "idx_product_category", columnList = "category"),
    @Index(name = "idx_product_pet_type", columnList = "petType"),
    @Index(name = "idx_product_status", columnList = "status"),
    @Index(name = "idx_product_created_at", columnList = "createdAt")
})
@SQLDelete(sql = "UPDATE products SET deleted_at = NOW() WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
@ToString(exclude = {"costPrice", "deletedAt"})
public class Product {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;
    
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    @Column(name = "cost_price", precision = 10, scale = 2)
    private BigDecimal costPrice;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "brand", length = 50)
    private String brand;
    
    @Column(name = "image_url", length = 500)
    private String imageUrl;
    
    @Column(name = "stock_quantity", nullable = false)
    @Builder.Default
    private Integer stockQuantity = 0;
    
    @Column(name = "min_stock_level")
    @Builder.Default
    private Integer minStockLevel = 5;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private ProductStatus status = ProductStatus.ACTIVE;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 20)
    private ProductCategory category;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "pet_type", nullable = false, length = 20)
    private PetType petType;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "age_group", nullable = false, length = 20)
    private AgeGroup ageGroup;
    
    @Column(name = "weight", precision = 8, scale = 3)
    private BigDecimal weight;
    
    @Column(name = "ingredients", columnDefinition = "TEXT")
    private String ingredients;
    
    @Column(name = "manufacturer")
    private String manufacturer;
    
    @Column(name = "country_of_origin", length = 50)
    private String countryOfOrigin;
    
    @Column(name = "meta_title", length = 100)
    private String metaTitle;
    
    @Column(name = "meta_description", length = 200)
    private String metaDescription;
    
    @Column(name = "tags", length = 500)
    private String tags;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
    
    // Enum Definitions
    public enum ProductStatus {
        ACTIVE("판매중"),
        INACTIVE("판매중지"),
        OUT_OF_STOCK("품절"),
        DISCONTINUED("단종"),
        COMING_SOON("출시예정");
        
        private final String description;
        
        ProductStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public enum ProductCategory {
        FOOD("사료", "주식"),
        SNACK("간식", "부식"),
        SUPPLEMENT("영양제", "건강보조"),
        TOY("장난감", "놀이용품"),
        ACCESSORY("액세서리", "장신구"),
        GROOMING("미용용품", "위생관리"),
        BEDDING("침구류", "수면용품"),
        CLOTHING("의류", "패션"),
        MEDICINE("의약품", "치료제"),
        HYGIENE("위생용품", "청결관리"),
        CARRIER("이동장", "운송용품"),
        HOUSE("하우스", "주거용품"),
        TRAINING("훈련용품", "교육"),
        OTHER("기타", "미분류");
        
        private final String koreanName;
        private final String description;
        
        ProductCategory(String koreanName, String description) {
            this.koreanName = koreanName;
            this.description = description;
        }
        
        public String getKoreanName() {
            return koreanName;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public enum PetType {
        DOG("강아지", "개"),
        CAT("고양이", "묘"),
        BIRD("새", "조류"),
        FISH("물고기", "어류"),
        REPTILE("파충류", "도마뱀/거북이 등"),
        SMALL_ANIMAL("소동물", "햄스터/토끼 등"),
        ALL("모든 반려동물", "공용");
        
        private final String koreanName;
        private final String description;
        
        PetType(String koreanName, String description) {
            this.koreanName = koreanName;
            this.description = description;
        }
        
        public String getKoreanName() {
            return koreanName;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public enum AgeGroup {
        BABY("베이비", "0-6개월", 0, 6),
        PUPPY("퍼피/키튼", "6개월-1년", 6, 12),
        YOUNG("영", "1-3년", 12, 36),
        ADULT("어덜트", "3-7년", 36, 84),
        SENIOR("시니어", "7년 이상", 84, 999),
        ALL_AGES("전연령", "모든 연령", 0, 999);
        
        private final String koreanName;
        private final String description;
        private final int minMonths;
        private final int maxMonths;
        
        AgeGroup(String koreanName, String description, int minMonths, int maxMonths) {
            this.koreanName = koreanName;
            this.description = description;
            this.minMonths = minMonths;
            this.maxMonths = maxMonths;
        }
        
        public String getKoreanName() {
            return koreanName;
        }
        
        public String getDescription() {
            return description;
        }
        
        public int getMinMonths() {
            return minMonths;
        }
        
        public int getMaxMonths() {
            return maxMonths;
        }
        
        public boolean isInRange(int months) {
            return months >= minMonths && months <= maxMonths;
        }
    }
    
    // Business Methods
    public void decreaseStock(int quantity) {
        if (this.stockQuantity < quantity) {
            throw new IllegalArgumentException("재고가 부족합니다. 현재 재고: " + this.stockQuantity);
        }
        this.stockQuantity -= quantity;
        
        if (this.stockQuantity == 0) {
            this.status = ProductStatus.OUT_OF_STOCK;
        }
    }
    
    public void increaseStock(int quantity) {
        this.stockQuantity += quantity;
        
        if (this.status == ProductStatus.OUT_OF_STOCK && this.stockQuantity > 0) {
            this.status = ProductStatus.ACTIVE;
        }
    }
    
    public boolean isLowStock() {
        return this.stockQuantity <= this.minStockLevel;
    }
    
    public boolean isAvailable() {
        return this.status == ProductStatus.ACTIVE && this.stockQuantity > 0;
    }
    
    public BigDecimal calculateMarginRate() {
        if (this.costPrice == null || this.price == null) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal margin = this.price.subtract(this.costPrice);
        return margin.divide(this.price, 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
    }
    
    @PrePersist
    public void prePersist() {
        if (this.status == null) {
            this.status = ProductStatus.ACTIVE;
        }
        if (this.stockQuantity == null) {
            this.stockQuantity = 0;
        }
        if (this.minStockLevel == null) {
            this.minStockLevel = 5;
        }
    }
    
    @PreUpdate
    public void preUpdate() {
        if (this.stockQuantity != null && this.stockQuantity == 0) {
            this.status = ProductStatus.OUT_OF_STOCK;
        }
    }
}