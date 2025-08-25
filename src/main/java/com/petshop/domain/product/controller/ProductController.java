package com.petshop.domain.product.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.petshop.domain.product.dto.request.ProductCreateDto;
import com.petshop.domain.product.dto.request.ProductSearchDto;
import com.petshop.domain.product.dto.request.ProductUpdateDto;
import com.petshop.domain.product.dto.response.ProductResponseDto;
import com.petshop.domain.product.dto.response.ProductStatsDto;
import com.petshop.domain.product.service.ProductService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "상품 API")
public class ProductController {
    
    private final ProductService productService;
    
    @Operation(summary = "상품 목록 조회")
    @GetMapping
    public ResponseEntity<Page<ProductResponseDto>> getProducts(@PageableDefault(size = 20) Pageable pageable) {
        log.debug("상품 리스트 조회 요청 - 페이지: {}", pageable);
        
        Page<ProductResponseDto> products = productService.getProducts(pageable);
        return ResponseEntity.ok(products);
    }
    
    @Operation(summary = "상품 상세 조회")
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDto> getProduct(@PathVariable Long id) {
        log.debug("상품 상세 조회 요청 - ID: {}", id);
        
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @Operation(summary = "상품 등록")
    @PostMapping
    public ResponseEntity<ProductResponseDto> createProduct(
            @Valid @RequestBody ProductCreateDto createDto) {
        log.debug("상품 생성 요청 - 이름: {}", createDto.getName());
        
        ProductResponseDto createdProduct = productService.createProduct(createDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }
    
    @Operation(summary = "상품 수정")
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDto> updateProduct(@PathVariable Long id,@Valid @RequestBody ProductUpdateDto updateDto) {
        log.debug("상품 수정 요청 - ID: {}, 변경 필드 수: {}", id, updateDto.getChangedFieldCount());
        
        ProductResponseDto updatedProduct = productService.updateProduct(id, updateDto);
        return ResponseEntity.ok(updatedProduct);
    }
    
    @Operation(summary = "상품 삭제")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        log.debug("상품 삭제 요청 - ID: {}", id);
        
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
    
    @Operation(summary = "상품 검색")
    @GetMapping("/search")
    public ResponseEntity<Page<ProductResponseDto>> searchProducts(@Valid @ModelAttribute ProductSearchDto searchDto,@PageableDefault(size = 20) Pageable pageable) {
        log.debug("상품 검색 요청 - 조건: {}", searchDto.getSearchSummary());
        
        Page<ProductResponseDto> products = productService.searchProducts(searchDto, pageable);
        return ResponseEntity.ok(products);
    }
    
    @Operation(summary = "인기 상품 조회")
    @GetMapping("/popular")
    public ResponseEntity<List<ProductResponseDto>> getPopularProducts(@RequestParam(defaultValue = "10") Integer limit) {
        log.debug("인기 상품 조회 요청 - 개수: {}", limit);
        
        List<ProductResponseDto> popularProducts = productService.getPopularProducts(limit);
        return ResponseEntity.ok(popularProducts);
    }
    
    @Operation(summary = "신상품 조회")
    @GetMapping("/new")
    public ResponseEntity<List<ProductResponseDto>> getNewProducts(@RequestParam(defaultValue = "10") Integer limit) {
        log.debug("신상품 조회 요청 - 개수: {}", limit);
        
        List<ProductResponseDto> newProducts = productService.getNewProducts(limit);
        return ResponseEntity.ok(newProducts);
    }
    
    @Operation(summary = "카테고리별 상품 조회")
    @GetMapping("/category/{category}")
    public ResponseEntity<Page<ProductResponseDto>> getProductsByCategory(@PathVariable String category,@PageableDefault(size = 20) Pageable pageable) {
        log.debug("카테고리별 상품 조회 요청 - 카테고리: {}", category);
        
        Page<ProductResponseDto> products = productService.getProductsByCategory(category, pageable);
        return ResponseEntity.ok(products);
    }
    
    @Operation(summary = "브랜드별 상품 조회")
    @GetMapping("/brand/{brand}")
    public ResponseEntity<Page<ProductResponseDto>> getProductsByBrand(@PathVariable String brand,@PageableDefault(size = 20) Pageable pageable) {
        log.debug("브랜드별 상품 조회 요청 - 브랜드: {}", brand);
        
        Page<ProductResponseDto> products = productService.getProductsByBrand(brand, pageable);
        return ResponseEntity.ok(products);
    }
    
    @Operation(summary = "상품 통계")
    @GetMapping("/stats")
    public ResponseEntity<ProductStatsDto> getProductStats() {
        log.debug("상품 통계 조회 요청");
        
        ProductStatsDto stats = productService.getProductStats();
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/test")
    public ResponseEntity<Page<ProductResponseDto>> test(@PageableDefault(size = 20) Pageable pageable) {
        log.debug("테스트");
        System.out.println("테스트");
        Page<ProductResponseDto> products = productService.getProducts(pageable);
        return ResponseEntity.ok(products);
    }
    
}