package com.petshop.global.error;

import lombok.Getter;

@Getter
public enum ErrorCode {
    
    // ========== 일반적인 에러 (1000번대) ==========
    INVALID_REQUEST(1000, 400, "잘못된 요청입니다"),
    VALIDATION_FAILED(1001, 400, "입력값 검증에 실패했습니다"),
    MISSING_PARAMETER(1002, 400, "필수 파라미터가 누락되었습니다"),
    INVALID_PARAMETER_TYPE(1003, 400, "파라미터 타입이 올바르지 않습니다"),
    METHOD_NOT_ALLOWED(1004, 405, "지원하지 않는 HTTP 메서드입니다"),
    INTERNAL_SERVER_ERROR(1005, 500, "서버 내부 오류가 발생했습니다"),
    
    // ========== 상품 관련 에러 (2000번대) ==========
    PRODUCT_NOT_FOUND(2000, 404, "상품을 찾을 수 없습니다"),
    DUPLICATE_PRODUCT(2001, 409, "이미 존재하는 상품입니다"),
    INSUFFICIENT_STOCK(2002, 400, "재고가 부족합니다"),
    PRODUCT_OUT_OF_STOCK(2003, 400, "품절된 상품입니다"),
    PRODUCT_DISCONTINUED(2004, 400, "단종된 상품입니다"),
    INVALID_PRODUCT_STATUS(2005, 400, "유효하지 않은 상품 상태입니다"),
    PRODUCT_PRICE_INVALID(2006, 400, "상품 가격이 유효하지 않습니다"),
    PRODUCT_CATEGORY_INVALID(2007, 400, "유효하지 않은 상품 카테고리입니다"),
    
    // ========== 검색 관련 에러 (3000번대) ==========
    INVALID_SEARCH_PARAMETER(3000, 400, "검색 조건이 올바르지 않습니다"),
    SEARCH_RESULT_TOO_LARGE(3001, 400, "검색 결과가 너무 많습니다"),
    INVALID_SORT_PARAMETER(3002, 400, "정렬 조건이 올바르지 않습니다"),
    INVALID_PAGE_PARAMETER(3003, 400, "페이지 정보가 올바르지 않습니다"),
    
    // ========== 권한 관련 에러 (4000번대) ==========
    UNAUTHORIZED(4000, 401, "인증이 필요합니다"),
    FORBIDDEN(4001, 403, "권한이 부족합니다"),
    ACCESS_DENIED(4002, 403, "접근이 거부되었습니다"),
    
    // ========== 데이터베이스 관련 에러 (5000번대) ==========
    DATA_INTEGRITY_VIOLATION(5000, 400, "데이터 무결성 제약 조건에 위배됩니다"),
    DATABASE_CONNECTION_ERROR(5001, 500, "데이터베이스 연결 오류가 발생했습니다"),
    TRANSACTION_ROLLBACK(5002, 500, "트랜잭션 처리 중 오류가 발생했습니다");
    
    private final int code;           // 비즈니스 에러 코드
    private final int status;         // HTTP 상태 코드
    private final String message;     // 기본 에러 메시지
    
    ErrorCode(int code, int status, String message) {
        this.code = code;
        this.status = status;
        this.message = message;
    }
    
    /**
     * 문자열 에러 코드 반환
     */
    public String getCode() {
        return "E" + String.format("%04d", code);
    }
}