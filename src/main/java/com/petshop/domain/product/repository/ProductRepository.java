package com.petshop.domain.product.repository;

import com.petshop.domain.product.entity.Product;
import com.petshop.domain.product.entity.Product.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // 기본 조회 메서드들
    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByCategory(ProductCategory category);
    List<Product> findByPetType(PetType petType);
    List<Product> findByPetTypeAndCategory(PetType petType, ProductCategory category);
    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    Page<Product> findByNameContainingIgnoreCaseAndCategoryAndPetType(
        String name, ProductCategory category, PetType petType, Pageable pageable);
    
    Page<Product> findByNameContainingIgnoreCaseAndCategory(String name, ProductCategory category, Pageable pageable);
    
    // 카테고리별 상품 조회 (페이징)
    Page<Product> findByCategoryOrderByCreatedAtDesc(ProductCategory category, Pageable pageable);
    
    // 브랜드별 상품 조회 (페이징)
    Page<Product> findByBrandOrderByCreatedAtDesc(String brand, Pageable pageable);
    
    // 신상품 조회 (생성일 기준)
    List<Product> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime after);
    
    // 인기 상품 조회 (실제 Entity 필드 기준으로 수정)
    @Query("SELECT p FROM Product p WHERE p.deletedAt IS NULL AND p.status = 'ACTIVE' " +
           "ORDER BY p.stockQuantity DESC, p.createdAt DESC")
    List<Product> findPopularProducts();
    
    // 카테고리별 상품 수 조회
    @Query("SELECT p.category, COUNT(p) FROM Product p WHERE p.deletedAt IS NULL GROUP BY p.category")
    List<Object[]> countByCategory();
    
    // 반려동물 타입별 상품 수 조회
    @Query("SELECT p.petType, COUNT(p) FROM Product p WHERE p.deletedAt IS NULL GROUP BY p.petType")
    List<Object[]> countByPetType();
    
    // 특정 상태의 상품 수 조회 (Enum 문자열로 수정)
    @Query("SELECT COUNT(p) FROM Product p WHERE p.deletedAt IS NULL AND p.status = :status")
    long countByStatus(@Param("status") ProductStatus status);
    
    // 전체 상품 가치 (가격 × 재고) - COALESCE 제거
    @Query("SELECT SUM(p.price * p.stockQuantity) FROM Product p WHERE p.deletedAt IS NULL")
    BigDecimal getTotalInventoryValue();
    
    // 브랜드별 상품 수
    @Query("SELECT COUNT(p) FROM Product p WHERE p.deletedAt IS NULL AND p.brand = :brand")
    long countByBrand(@Param("brand") String brand);
    
    // 중복 상품 체크 (브랜드 + 상품명)
    @Query("SELECT COUNT(p) > 0 FROM Product p WHERE p.deletedAt IS NULL " +
           "AND p.name = :name AND p.brand = :brand")
    boolean existsByNameAndBrand(@Param("name") String name, @Param("brand") String brand);
    
    // Soft Delete 관련
    @Query(value = "SELECT * FROM products WHERE deleted_at IS NOT NULL ORDER BY deleted_at DESC", 
           nativeQuery = true)
    List<Product> findDeletedProducts();
    
    @Modifying @Transactional
    @Query("UPDATE Product p SET p.deletedAt = NULL WHERE p.id = :id")
    void restoreProduct(@Param("id") Long id);
    
    // 통합 검색 쿼리
    @Query(value = """
            SELECT * FROM products 
            WHERE deleted_at IS NULL
            AND (:keyword IS NULL OR 
                 name LIKE CONCAT('%', :keyword, '%') OR 
                 description LIKE CONCAT('%', :keyword, '%') OR 
                 brand LIKE CONCAT('%', :keyword, '%'))
            AND (:name IS NULL OR name LIKE CONCAT('%', :name, '%'))
            AND (:category IS NULL OR category = :category)
            AND (:petType IS NULL OR pet_type = :petType)
            AND (:ageGroup IS NULL OR age_group = :ageGroup)
            AND (:status IS NULL OR status = :status)
            AND (:brand IS NULL OR brand LIKE CONCAT('%', :brand, '%'))
            AND (:minPrice IS NULL OR price >= :minPrice)
            AND (:maxPrice IS NULL OR price <= :maxPrice)
            ORDER BY 
                CASE WHEN :sortBy = 'name' AND :sortDirection = 'ASC' THEN name END ASC,
                CASE WHEN :sortBy = 'name' AND :sortDirection = 'DESC' THEN name END DESC,
                CASE WHEN :sortBy = 'price' AND :sortDirection = 'ASC' THEN price END ASC,
                CASE WHEN :sortBy = 'price' AND :sortDirection = 'DESC' THEN price END DESC,
                CASE WHEN :sortBy = 'createdAt' AND :sortDirection = 'ASC' THEN created_at END ASC,
                CASE WHEN :sortBy = 'createdAt' AND :sortDirection = 'DESC' THEN created_at END DESC,
                created_at DESC
            """, nativeQuery = true)
    List<Product> searchProducts(
        @Param("keyword") String keyword,
        @Param("name") String name,
        @Param("category") String category,
        @Param("petType") String petType,
        @Param("ageGroup") String ageGroup,
        @Param("status") String status,
        @Param("brand") String brand,
        @Param("minPrice") BigDecimal minPrice,
        @Param("maxPrice") BigDecimal maxPrice,
        @Param("sortBy") String sortBy,
        @Param("sortDirection") String sortDirection);
}