package com.petshop.domain.product.mapper;

import com.petshop.domain.product.dto.request.*;
import com.petshop.domain.product.dto.response.*;
import com.petshop.domain.product.entity.Product;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ProductMapper {
    
    // CreateDto -> Entity (실제 Entity 필드만 매핑)
    public Product toEntityFromCreateDto(ProductCreateDto dto) {
        if (dto == null) return null;
        
        return Product.builder()
                .name(dto.getName())
                .price(dto.getPrice())
                .description(dto.getDescription())
                .category(dto.getCategory())
                .petType(dto.getPetType())
                .ageGroup(dto.getAgeGroup())
                .brand(dto.getBrand())
                .stockQuantity(dto.getStockQuantity())
                .imageUrl(dto.getImageUrl())
                .costPrice(dto.getCostPrice())
                .ingredients(dto.getIngredients()) 
                .manufacturer(dto.getBrand())       
                .build();
    }
    
    // Entity -> ResponseDto (실제 Entity 필드만 매핑)
    public ProductResponseDto toResponseDto(Product entity) {
        if (entity == null) return null;
        
        return ProductResponseDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .price(entity.getPrice())
                .description(entity.getDescription())
                .status(entity.getStatus())
                .category(entity.getCategory())
                .petType(entity.getPetType())
                .ageGroup(entity.getAgeGroup())
                .brand(entity.getBrand())
                .stockQuantity(entity.getStockQuantity())
                .imageUrl(entity.getImageUrl())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .ingredients(entity.getIngredients())  // Entity에 있는 필드만
                // nutritionInfo 등은 Entity에 없으므로 제외
                .build();
    }
    
    // Entity List -> ResponseDto List
    public List<ProductResponseDto> toResponseDtoList(List<Product> entities) {
        if (entities == null) return null;
        
        return entities.stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }
    
    // UpdateDto를 기존 Entity에 적용 (실제 Entity 필드만)
    public void updateEntityFromDto(Product entity, ProductUpdateDto dto) {
        if (entity == null || dto == null) return;
        
        if (dto.getName() != null) {
            entity.setName(dto.getName());
        }
        if (dto.getPrice() != null) {
            entity.setPrice(dto.getPrice());
        }
        if (dto.getDescription() != null) {
            entity.setDescription(dto.getDescription());
        }
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
        if (dto.getCategory() != null) {
            entity.setCategory(dto.getCategory());
        }
        if (dto.getPetType() != null) {
            entity.setPetType(dto.getPetType());
        }
        if (dto.getAgeGroup() != null) {
            entity.setAgeGroup(dto.getAgeGroup());
        }
        if (dto.getBrand() != null) {
            entity.setBrand(dto.getBrand());
            entity.setManufacturer(dto.getBrand()); // brand -> manufacturer도 업데이트
        }
        if (dto.getStockQuantity() != null) {
            entity.setStockQuantity(dto.getStockQuantity());
        }
        if (dto.getImageUrl() != null) {
            entity.setImageUrl(dto.getImageUrl());
        }
        if (dto.getIngredients() != null) {
            entity.setIngredients(dto.getIngredients());
        }
        if (dto.getCostPrice() != null) {
            entity.setCostPrice(dto.getCostPrice());
        }
        // Entity에 없는 필드들은 제외
        // nutritionInfo, usageInstructions, warningInfo, freeShipping, deliveryDays 등
    }
    
    // SearchDto -> Repository 파라미터 변환
    public SearchParams toSearchParams(ProductSearchDto dto) {
        return new SearchParams(dto);
    }
    
    // 검색 파라미터 헬퍼 클래스
    public static class SearchParams {
        public final String keyword;
        public final String name;
        public final String category;
        public final String petType;
        public final String ageGroup;
        public final String status;
        public final String brand;
        
        public SearchParams(ProductSearchDto dto) {
            this.keyword = dto.getKeyword();
            this.name = dto.getName();
            this.category = dto.getCategory() != null ? dto.getCategory().name() : null;
            this.petType = dto.getPetType() != null ? dto.getPetType().name() : null;
            this.ageGroup = dto.getAgeGroup() != null ? dto.getAgeGroup().name() : null;
            this.status = dto.getStatus() != null ? dto.getStatus().name() : null;
            this.brand = dto.getBrand();
        }
    }
}