package com.petshop.global.error;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 표준 에러 응답 DTO
 */
@Getter
@Builder
public class ErrorResponse {
    
    private final int status;                    // HTTP 상태 코드
    private final String code;                   // 비즈니스 에러 코드
    private final String message;                // 사용자용 에러 메시지
    private final String detail;                 // 상세 설명 (선택적)
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private final LocalDateTime timestamp;       // 에러 발생 시간
    
    private final String path;                   // 요청 경로
    private final String method;                 // HTTP 메서드
    
    private final List<FieldError> errors;       // 필드 검증 에러 목록 (검증 실패 시)
    
    /**
     * 필드 검증 에러 정보
     */
    @Getter
    @Builder
    public static class FieldError {
        private final String field;      // 필드명
        private final Object value;      // 입력된 값
        private final String message;    // 에러 메시지
    }
    
    /**
     * 단순 에러 응답 생성 (필드 에러 없음)
     */
    public static ErrorResponse of(ErrorCode errorCode, String path, String method) {
        return ErrorResponse.builder()
                .status(errorCode.getStatus())
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .timestamp(LocalDateTime.now())
                .path(path)
                .method(method)
                .build();
    }
    
    /**
     * 검증 에러 응답 생성 (필드 에러 포함)
     */
    public static ErrorResponse of(ErrorCode errorCode, List<FieldError> errors, String path, String method) {
        return ErrorResponse.builder()
                .status(errorCode.getStatus())
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .errors(errors)
                .timestamp(LocalDateTime.now())
                .path(path)
                .method(method)
                .build();
    }
    
    /**
     * 동적 메시지가 있는 에러 응답 생성
     */
    public static ErrorResponse of(ErrorCode errorCode, String dynamicMessage, String path, String method) {
        return ErrorResponse.builder()
                .status(errorCode.getStatus())
                .code(errorCode.getCode())
                .message(dynamicMessage)
                .detail(errorCode.getMessage())
                .timestamp(LocalDateTime.now())
                .path(path)
                .method(method)
                .build();
    }
}