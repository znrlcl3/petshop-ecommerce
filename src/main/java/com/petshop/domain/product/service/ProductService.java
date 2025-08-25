package com.petshop.domain.product.service;

import com.petshop.domain.product.dto.request.*;
import com.petshop.domain.product.dto.response.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ProductService {
    
    // 기본 CRUD (DTO 사용)
    Page<ProductResponseDto> getProducts(Pageable pageable);
    Optional<ProductResponseDto> getProductById(Long id);
    ProductResponseDto createProduct(ProductCreateDto createDto);
    ProductResponseDto updateProduct(Long id, ProductUpdateDto updateDto);
    void deleteProduct(Long id);
    
    // 검색 기능
    Page<ProductResponseDto> searchProducts(ProductSearchDto searchDto, Pageable pageable);
    
    // 추가 조회 기능
    List<ProductResponseDto> getPopularProducts(Integer limit);
    List<ProductResponseDto> getNewProducts(Integer limit);
    Page<ProductResponseDto> getProductsByCategory(String category, Pageable pageable);
    Page<ProductResponseDto> getProductsByBrand(String brand, Pageable pageable);
    
    // 통계
    ProductStatsDto getProductStats();
    
    // 관리자 기능
    List<ProductResponseDto> getDeletedProducts();
    ProductResponseDto restoreProduct(Long id);
    
    // 유틸리티
    boolean existsById(Long id);
    long getTotalCount();
}