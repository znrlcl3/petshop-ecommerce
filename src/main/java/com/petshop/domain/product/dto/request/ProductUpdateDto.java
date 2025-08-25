package com.petshop.domain.product.dto.request;

import com.petshop.domain.product.entity.Product.*;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;

@Getter
@Builder
@NoArgsConstructor(force = true)
@AllArgsConstructor
public class ProductUpdateDto {
    
    @Size(max = 100, message = "상품명은 100자 이하")
    private final String name;
    
    @DecimalMin(value = "0.01", message = "가격은 0보다 커야 합니다")
    @Digits(integer = 10, fraction = 2)
    private final BigDecimal price;
    
    @Size(max = 1000, message = "상품 설명은 1000자 이하")
    private final String description;
    
    @Size(max = 5000, message = "상세 설명은 5000자 이하")
    private final String detailedDescription;
    
    private final ProductStatus status;
    private final ProductCategory category;
    private final PetType petType;
    private final AgeGroup ageGroup;
    
    @Size(max = 50, message = "브랜드명은 50자 이하")
    private final String brand;
    
    @Min(value = 0, message = "재고는 0 이상")
    private final Integer stockQuantity;
    
    @Pattern(regexp = "^https?://.*\\.(jpg|jpeg|png|gif|webp)$", 
             message = "올바른 이미지 URL")
    private final String imageUrl;
    
    private final List<@Pattern(regexp = "^https?://.*\\.(jpg|jpeg|png|gif|webp)$") String> additionalImages;
    
    @Size(max = 2000, message = "성분 정보는 2000자 이하")
    private final String ingredients;
    
    @Size(max = 2000, message = "영양 정보는 2000자 이하")
    private final String nutritionInfo;
    
    @Size(max = 1000, message = "사용법은 1000자 이하")
    private final String usageInstructions;
    
    @Size(max = 1000, message = "주의사항은 1000자 이하")
    private final String warningInfo;
    
    private final Boolean freeShipping;
    
    @Min(value = 1, message = "배송일은 1일 이상")
    @Max(value = 30, message = "배송일은 30일 이하")
    private final Integer deliveryDays;
    
    @DecimalMin(value = "0.01", message = "원가는 0보다 커야 합니다")
    private final BigDecimal costPrice;
    
    @Size(max = 500, message = "공급업체 정보는 500자 이하")
    private final String supplierInfo;
    
    @Size(max = 1000, message = "내부 메모는 1000자 이하")
    private final String internalNotes;
    
    @Size(max = 500, message = "수정 사유는 500자 이하")
    private final String updateReason;
    
    public int getChangedFieldCount() {
        int count = 0;
        if (name != null) count++;
        if (price != null) count++;
        if (description != null) count++;
        if (status != null) count++;
        if (category != null) count++;
        if (stockQuantity != null) count++;
        if (costPrice != null) count++;
        return count;
    }
    
    public boolean hasCriticalChanges() {
        return price != null || status != null || stockQuantity != null;
    }
    
    public String getChangeSummary() {
        List<String> changes = new ArrayList<>();
        
        if (price != null) changes.add("가격");
        if (stockQuantity != null) changes.add("재고");
        if (status != null) changes.add("상태");
        if (name != null) changes.add("상품명");
        if (description != null) changes.add("설명");
        
        if (changes.isEmpty()) return "변경 없음";
        return String.join(", ", changes) + " 변경";
    }
    
    @AssertTrue(message = "원가는 판매가보다 낮아야 합니다")
    public boolean isCostPriceValid() {
        if (price == null || costPrice == null) return true;
        return costPrice.compareTo(price) < 0;
    }
    
    @AssertTrue(message = "물고기 상품에는 강아지/고령 연령대 적용 불가")
    public boolean isPetTypeAndAgeGroupValid() {
        if (petType != PetType.FISH) return true;
        if (ageGroup == null) return true;
        return ageGroup != AgeGroup.PUPPY && ageGroup != AgeGroup.SENIOR;
    }
}