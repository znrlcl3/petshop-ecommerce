package com.petshop.domain.product.service.impl;

import com.petshop.domain.product.dto.request.*;
import com.petshop.domain.product.dto.response.*;
import com.petshop.domain.product.entity.Product;
import com.petshop.domain.product.entity.Product.*;
import com.petshop.domain.product.mapper.ProductMapper;
import com.petshop.domain.product.repository.ProductRepository;
import com.petshop.domain.product.service.ProductService;
import com.petshop.global.exception.DuplicateProductException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {
    
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    
    @Override
    public Page<ProductResponseDto> getProducts(Pageable pageable) {
        log.debug("상품 리스트 조회 - 페이지: {}", pageable);
        
        Page<Product> productPage = productRepository.findAll(pageable);
        List<ProductResponseDto> responseDtos = productMapper.toResponseDtoList(productPage.getContent());
        
        return new PageImpl<>(responseDtos, pageable, productPage.getTotalElements());
    }
    
    @Override
    public Optional<ProductResponseDto> getProductById(Long id) {
        log.debug("상품 상세 조회 - ID: {}", id);
        
        return productRepository.findById(id)
                .map(productMapper::toResponseDto);
    }
    
    @Override
    @Transactional
    public ProductResponseDto createProduct(ProductCreateDto createDto) {
        log.debug("상품 생성 - 이름: {}", createDto.getName());
        
        // 중복 검증
        if (isDuplicateProduct(createDto.getName(), createDto.getBrand())) {
            throw new DuplicateProductException(createDto.getName(), createDto.getBrand());
        }
        
        // DTO -> Entity 변환
        Product product = productMapper.toEntityFromCreateDto(createDto);
        
        // 저장
        Product savedProduct = productRepository.save(product);
        
        log.info("상품 생성 완료 - ID: {}, 이름: {}", savedProduct.getId(), savedProduct.getName());
        return productMapper.toResponseDto(savedProduct);
    }
    
    @Override
    @Transactional
    public ProductResponseDto updateProduct(Long id, ProductUpdateDto updateDto) {
        log.debug("상품 수정 - ID: {}", id);
        
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("상품을 찾을 수 없습니다: " + id));
        
        // DTO 정보를 기존 Entity에 적용
        productMapper.updateEntityFromDto(existingProduct, updateDto);
        
        // 저장
        Product updatedProduct = productRepository.save(existingProduct);
        
        log.info("상품 수정 완료 - ID: {}, 변경사항: {}", id, updateDto.getChangeSummary());
        return productMapper.toResponseDto(updatedProduct);
    }
    
    @Override
    @Transactional
    public void deleteProduct(Long id) {
        log.debug("상품 삭제 - ID: {}", id);
        
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("상품을 찾을 수 없습니다: " + id);
        }
        
        productRepository.deleteById(id);
        
        log.info("상품 삭제 완료 - ID: {}", id);
    }
    
    @Override
    public Page<ProductResponseDto> searchProducts(ProductSearchDto searchDto, Pageable pageable) {
        log.debug("상품 검색 - 조건: {}", searchDto.getSearchSummary());
        
        // 검색 파라미터 변환
        ProductMapper.SearchParams params = productMapper.toSearchParams(searchDto);
        
        // Repository에서 검색 실행
        List<Product> products = productRepository.searchProducts(
                params.keyword,
                params.name,
                params.category,
                params.petType,
                params.ageGroup,
                params.status,
                params.brand,
                searchDto.getMinPrice(),
                searchDto.getMaxPrice(),
                searchDto.getSortBy(),
                searchDto.getSortDirection()
        );
        
        // 페이징 처리
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), products.size());
        List<Product> pagedProducts = products.subList(start, end);
        
        // DTO 변환
        List<ProductResponseDto> responseDtos = productMapper.toResponseDtoList(pagedProducts);
        
        return new PageImpl<>(responseDtos, pageable, products.size());
    }
    
    @Override
    public List<ProductResponseDto> getPopularProducts(Integer limit) {
        log.debug("인기 상품 조회 - 개수: {}", limit);
        
        List<Product> products = productRepository.findPopularProducts()
                .stream()
                .limit(limit)
                .toList();
        
        return productMapper.toResponseDtoList(products);
    }
    
    @Override
    public List<ProductResponseDto> getNewProducts(Integer limit) {
        log.debug("신상품 조회 - 개수: {}", limit);
        
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        List<Product> products = productRepository.findByCreatedAtAfterOrderByCreatedAtDesc(weekAgo)
                .stream()
                .limit(limit)
                .toList();
        
        return productMapper.toResponseDtoList(products);
    }
    
    @Override
    public Page<ProductResponseDto> getProductsByCategory(String category, Pageable pageable) {
        log.debug("카테고리별 상품 조회 - 카테고리: {}", category);
        
        try {
            ProductCategory productCategory = ProductCategory.valueOf(category.toUpperCase());
            Page<Product> productPage = productRepository.findByCategoryOrderByCreatedAtDesc(productCategory, pageable);
            List<ProductResponseDto> responseDtos = productMapper.toResponseDtoList(productPage.getContent());
            
            return new PageImpl<>(responseDtos, pageable, productPage.getTotalElements());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("올바르지 않은 카테고리입니다: " + category);
        }
    }
    
    @Override
    public Page<ProductResponseDto> getProductsByBrand(String brand, Pageable pageable) {
        log.debug("브랜드별 상품 조회 - 브랜드: {}", brand);
        
        Page<Product> productPage = productRepository.findByBrandOrderByCreatedAtDesc(brand, pageable);
        List<ProductResponseDto> responseDtos = productMapper.toResponseDtoList(productPage.getContent());
        
        return new PageImpl<>(responseDtos, pageable, productPage.getTotalElements());
    }
    
    @Override
    public ProductStatsDto getProductStats() {
        log.debug("상품 통계 조회");
        
        // 카테고리별 통계
        Map<String, Long> categoryStats = productRepository.countByCategory()
                .stream()
                .collect(Collectors.toMap(
                        arr -> arr[0].toString(),
                        arr -> (Long) arr[1]
                ));
        
        // 반려동물 타입별 통계  
        Map<String, Long> petTypeStats = productRepository.countByPetType()
                .stream()
                .collect(Collectors.toMap(
                        arr -> arr[0].toString(),
                        arr -> (Long) arr[1]
                ));
        
        return ProductStatsDto.builder()
                .totalCount(productRepository.count())
                .activeCount(productRepository.countByStatus(ProductStatus.ACTIVE))
                .outOfStockCount(productRepository.countByStatus(ProductStatus.OUT_OF_STOCK))
                .totalValue(productRepository.getTotalInventoryValue())
                .categoryStats(categoryStats)
                .petTypeStats(petTypeStats)
                .build();
    }
    
    @Override
    public List<ProductResponseDto> getDeletedProducts() {
        log.debug("삭제된 상품 조회");
        
        List<Product> deletedProducts = productRepository.findDeletedProducts();
        return productMapper.toResponseDtoList(deletedProducts);
    }
    
    @Override
    @Transactional
    public ProductResponseDto restoreProduct(Long id) {
        log.debug("상품 복구 - ID: {}", id);
        
        productRepository.restoreProduct(id);
        
        Product restoredProduct = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("상품을 찾을 수 없습니다: " + id));
        
        log.info("상품 복구 완료 - ID: {}", id);
        return productMapper.toResponseDto(restoredProduct);
    }
    
    @Override
    public boolean existsById(Long id) {
        return productRepository.existsById(id);
    }
    
    @Override
    public long getTotalCount() {
        return productRepository.count();
    }
    
    // 비즈니스 검증 메서드
    private boolean isDuplicateProduct(String name, String brand) {
        return productRepository.existsByNameAndBrand(name, brand);
    }
}