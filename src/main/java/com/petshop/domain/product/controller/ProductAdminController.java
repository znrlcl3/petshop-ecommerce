package com.petshop.domain.product.controller;

import com.petshop.domain.product.dto.request.*;
import com.petshop.domain.product.dto.response.*;
import com.petshop.domain.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 관리자용 상품 API Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
// @PreAuthorize("hasRole('ADMIN')") // 실제 프로젝트에서는 권한 체크 추가
public class ProductAdminController {
    
    private final ProductService productService;
    
    /**
     * 관리자용 상품 리스트 조회
     */
    @GetMapping
    public ResponseEntity<Page<ProductResponseDto>> getProductsForAdmin(
            @Valid @ModelAttribute ProductSearchDto searchDto,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("관리자용 상품 리스트 조회 요청");
        
        Page<ProductResponseDto> products = productService.searchProducts(searchDto, pageable);
        return ResponseEntity.ok(products);
    }
    
    /**
     * 삭제된 상품 조회 (관리자용)
     */
    @GetMapping("/deleted")
    public ResponseEntity<List<ProductResponseDto>> getDeletedProducts() {
        log.debug("삭제된 상품 조회 요청");
        
        List<ProductResponseDto> deletedProducts = productService.getDeletedProducts();
        return ResponseEntity.ok(deletedProducts);
    }
    
    /**
     * 상품 복구 (관리자용)
     */
    @PutMapping("/{id}/restore")
    public ResponseEntity<ProductResponseDto> restoreProduct(@PathVariable Long id) {
        log.debug("상품 복구 요청 - ID: {}", id);
        
        ProductResponseDto restoredProduct = productService.restoreProduct(id);
        return ResponseEntity.ok(restoredProduct);
    }
}