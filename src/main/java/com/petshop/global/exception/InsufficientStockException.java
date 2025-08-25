package com.petshop.global.exception;

import com.petshop.global.error.ErrorCode;

public class InsufficientStockException extends BusinessException {
    
    public InsufficientStockException(String productName, int requestedQuantity, int availableStock) {
        super(ErrorCode.INSUFFICIENT_STOCK, 
              String.format("'%s' 상품의 재고가 부족합니다. 요청: %d개, 재고: %d개", 
                          productName, requestedQuantity, availableStock));
    }
}