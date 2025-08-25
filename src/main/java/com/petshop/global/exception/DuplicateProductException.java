package com.petshop.global.exception;

import com.petshop.global.error.ErrorCode;

public class DuplicateProductException extends BusinessException {
    
    public DuplicateProductException(String productName, String brand) {
        super(ErrorCode.DUPLICATE_PRODUCT, 
              String.format("브랜드 '%s'에 이미 '%s' 상품이 존재합니다", brand, productName));
    }
}