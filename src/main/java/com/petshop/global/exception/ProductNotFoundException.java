package com.petshop.global.exception;

import com.petshop.global.error.ErrorCode;

public class ProductNotFoundException extends BusinessException {
    
    public ProductNotFoundException(Long productId) {
        super(ErrorCode.PRODUCT_NOT_FOUND, 
              String.format("ID가 %d인 상품을 찾을 수 없습니다", productId),
              productId);
    }
    
    public ProductNotFoundException(String productName) {
        super(ErrorCode.PRODUCT_NOT_FOUND, 
              String.format("'%s' 상품을 찾을 수 없습니다", productName));
    }
}
