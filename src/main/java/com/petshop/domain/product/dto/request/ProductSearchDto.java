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
public class ProductSearchDto {
    
    @Size(max = 100, message = "검색어는 100자 이하")
    private final String keyword;
    
    @Size(max = 100, message = "상품명 검색어는 100자 이하")
    private final String name;
    
    private final ProductCategory category;
    private final PetType petType;
    private final AgeGroup ageGroup;
    private final ProductStatus status;
    
    @Size(max = 50, message = "브랜드명은 50자 이하")
    private final String brand;
    
    @DecimalMin(value = "0", message = "최소 가격은 0 이상")
    private final BigDecimal minPrice;
    
    @DecimalMin(value = "0", message = "최대 가격은 0 이상")
    private final BigDecimal maxPrice;
    
    @Builder.Default
    private final Boolean inStockOnly = false;
    
    private final Boolean freeShippingOnly;
    private final Boolean newProductsOnly;
    private final Boolean bestSellersOnly;
    
    @DecimalMin(value = "0")
    @DecimalMax(value = "5")
    private final Double minRating;
    
    @Min(value = 0)
    private final Integer minReviewCount;
    
    @Builder.Default
    private final String sortBy = "createdAt";
    
    @Builder.Default
    private final String sortDirection = "DESC";
    
    @Min(value = 0, message = "페이지는 0 이상")
    @Builder.Default
    private final Integer page = 0;
    
    @Min(value = 1, message = "페이지 크기는 1 이상")
    @Max(value = 100, message = "페이지 크기는 100 이하")
    @Builder.Default
    private final Integer size = 20;
    
    @AssertTrue(message = "최대 가격은 최소 가격보다 커야 합니다")
    public boolean isPriceRangeValid() {
        if (minPrice == null || maxPrice == null) return true;
        return maxPrice.compareTo(minPrice) >= 0;
    }
    
    @AssertTrue(message = "정렬 방향은 ASC 또는 DESC만 가능합니다")
    public boolean isSortDirectionValid() {
        if (sortDirection == null) return true;
        return "ASC".equalsIgnoreCase(sortDirection) || "DESC".equalsIgnoreCase(sortDirection);
    }
    
    @AssertTrue(message = "지원하지 않는 정렬 기준입니다")
    public boolean isSortByValid() {
        if (sortBy == null) return true;
        return List.of("createdAt", "price", "name", "rating", "purchaseCount", "reviewCount")
                          .contains(sortBy);
    }
    
    public boolean hasSearchCondition() {
        return keyword != null || name != null || category != null || 
               petType != null || ageGroup != null || brand != null ||
               minPrice != null || maxPrice != null || status != null;
    }
    
    public boolean hasFilterCondition() {
        return inStockOnly || freeShippingOnly || newProductsOnly || 
               bestSellersOnly || minRating != null || minReviewCount != null;
    }
    
    public String getSearchSummary() {
        List<String> conditions = new ArrayList<>();
        
        if (keyword != null) conditions.add("키워드: " + keyword);
        if (name != null) conditions.add("상품명: " + name);
        if (category != null) conditions.add("카테고리: " + category);
        if (petType != null) conditions.add("동물: " + petType);
        if (brand != null) conditions.add("브랜드: " + brand);
        if (minPrice != null || maxPrice != null) {
            conditions.add("가격: " + 
                (minPrice != null ? minPrice : "0") + "~" + 
                (maxPrice != null ? maxPrice : "무제한"));
        }
        
        return conditions.isEmpty() ? "전체 조회" : String.join(", ", conditions);
    }
    
    public int getActiveFilterCount() {
        int count = 0;
        if (inStockOnly) count++;
        if (freeShippingOnly) count++;
        if (newProductsOnly) count++;
        if (bestSellersOnly) count++;
        if (minRating != null) count++;
        if (minReviewCount != null) count++;
        return count;
    }
    
    public boolean isComplexSearch() {
        return hasSearchCondition() && hasFilterCondition() && getActiveFilterCount() >= 3;
    }
}