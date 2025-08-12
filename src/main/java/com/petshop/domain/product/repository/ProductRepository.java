package com.petshop.domain.product.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.petshop.domain.product.entity.Product;


@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
	
    // JpaRepository가 제공하는 기본 메서드들:
    // findAll() - 모든 상품 조회
    // findById(Long id) - ID로 상품 조회  
    // save(Product product) - 상품 저장/수정
    // deleteById(Long id) - ID로 상품 삭제
    // count() - 전체 상품 수
	    
    // 기본 메서드들은 @Where 조건으로 삭제되지 않은 상품만 조회됨
    
    // 삭제된 상품들 조회 (관리자용)
    @Query(value = "SELECT * FROM products WHERE deleted_at IS NOT NULL", nativeQuery = true)
    List<Product> findDeletedProducts();
    
    // 모든 상품 조회 (삭제된 것도 포함)
    @Query("SELECT p FROM Product p")
    List<Product> findAllIncludingDeleted();
    
    // Soft Delete된 상품 복구
    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.deletedAt = NULL WHERE p.id = :id")
    void restoreProduct(@Param("id") Long id);
    
    // Hard Delete (진짜 삭제 - 관리자용)
    @Modifying
    @Transactional
    @Query("DELETE FROM Product p WHERE p.id = :id")
    void hardDeleteProduct(@Param("id") Long id);
}

