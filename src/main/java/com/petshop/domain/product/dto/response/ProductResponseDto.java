package com.petshop.domain.product.dto.response;

import com.petshop.domain.product.entity.Product.*;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class ProductResponseDto {
    
    private final Long id;
    private final String name;
    private final BigDecimal price;
    private final String description;
    private final ProductStatus status;
    private final ProductCategory category;
    private final PetType petType;
    private final AgeGroup ageGroup;
    private final String brand;
    private final Integer stockQuantity;
    private final String imageUrl;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    
    private final String ingredients;
    private final BigDecimal weight;
    private final String manufacturer;
    private final String countryOfOrigin;
    private final String tags;
    private final BigDecimal costPrice;  // 관리자용 (필요시 null 처리)
    
    /**
     * 재고 상태 계산
     */
    public Boolean getInStock() {
        return stockQuantity != null && stockQuantity > 0 && 
               status == ProductStatus.ACTIVE;
    }
    
    /**
     * 가격 포맷팅
     */
    public String getFormattedPrice() {
        if (price == null) return "";
        return String.format("%,d원", price.intValue());
    }
    
    /**
     * 카테고리 한글명
     */
    public String getCategoryDisplayName() {
        if (category == null) return "";
        return switch (category) {
            case FOOD -> "사료";
            case SNACK -> "간식";
            case SUPPLEMENT -> "영양제";
            case TOY -> "장난감";
            case ACCESSORY -> "액세서리";
            case GROOMING -> "미용용품";
            case BEDDING -> "침구";
            case CLOTHING -> "의류";
            case MEDICINE -> "의약품";
            case HYGIENE -> "위생용품";
            case CARRIER -> "이동장";
            case HOUSE -> "하우스";
            case TRAINING -> "훈련용품";
            case OTHER -> "기타";
        };
    }
    
    /**
     * 반려동물 타입 한글명
     */
    public String getPetTypeDisplayName() {
        if (petType == null) return "";
        return switch (petType) {
            case DOG -> "강아지";
            case CAT -> "고양이";
            case BIRD -> "새";
            case FISH -> "물고기";
            case REPTILE -> "파충류";
            case SMALL_ANIMAL -> "소동물";
            case ALL -> "모든 동물";
        };
    }
    
    /**
     * 연령대 한글명
     */
    public String getAgeGroupDisplayName() {
        if (ageGroup == null) return "";
        return switch (ageGroup) {
            case BABY -> "베이비";
            case PUPPY -> "퍼피/키튼";
            case YOUNG -> "영";
            case ADULT -> "성인용";
            case SENIOR -> "고령용";
            case ALL_AGES -> "전연령";
        };
    }
    
    /**
     * 상품 상태 한글명
     */
    public String getStatusDisplayName() {
        if (status == null) return "";
        return switch (status) {
            case ACTIVE -> "판매중";
            case INACTIVE -> "판매중지";
            case OUT_OF_STOCK -> "품절";
            case DISCONTINUED -> "단종";
            case COMING_SOON -> "출시예정";
        };
    }
    
    /**
     * 재고 상태 메시지
     */
    public String getStockStatusMessage() {
        if (stockQuantity == null || stockQuantity <= 0) {
            return "품절";
        } else if (stockQuantity <= 5) {
            return "재고 부족 (남은 수량: " + stockQuantity + "개)";
        } else if (stockQuantity <= 10) {
            return "품절 임박";
        } else {
            return "재고 충분";
        }
    }
    
    /**
     * 무게 표시용 (kg)
     */
    public String getFormattedWeight() {
        if (weight == null) return "";
        return String.format("%.1fkg", weight);
    }
    
    /**
     * 신상품 여부 (7일 이내)
     */
    public Boolean getIsNew() {
        if (createdAt == null) return false;
        return createdAt.isAfter(LocalDateTime.now().minusDays(7));
    }
    
    /**
     * 종합 뱃지 텍스트
     */
    public String getBadgeText() {
        if (getIsNew()) return "NEW";
        if (stockQuantity != null && stockQuantity <= 5) return "재고부족";
        return null;
    }
    
    /**
     * 구매 가능 여부
     */
    public Boolean isPurchasable() {
        return getInStock() && status == ProductStatus.ACTIVE;
    }
    
    /**
     * 태그 리스트 (쉼표 구분 문자열 -> 배열)
     */
    public String[] getTagArray() {
        if (tags == null || tags.trim().isEmpty()) return new String[0];
        return tags.split(",");
    }
    
    /**
     * 원산지 표시 (국가 + 제조사)
     */
    public String getOriginInfo() {
        StringBuilder info = new StringBuilder();
        
        if (countryOfOrigin != null && !countryOfOrigin.trim().isEmpty()) {
            info.append(countryOfOrigin);
        }
        
        if (manufacturer != null && !manufacturer.trim().isEmpty()) {
            if (info.length() > 0) info.append(" / ");
            info.append(manufacturer);
        }
        
        return info.toString();
    }
    
    /**
     * 관리자용 마진율 계산 (costPrice가 있을 때만)
     */
    public String getMarginRate() {
        if (price == null || costPrice == null || costPrice.compareTo(BigDecimal.ZERO) == 0) {
            return "0%";
        }
        
        BigDecimal margin = price.subtract(costPrice);
        BigDecimal rate = margin.divide(price, 4, BigDecimal.ROUND_HALF_UP)
                               .multiply(BigDecimal.valueOf(100));
        
        return String.format("%.1f%%", rate);
    }
}