package com.petshop.global.error;

import com.petshop.global.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 글로벌 예외 처리 핸들러
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * 비즈니스 예외 처리 (우리가 직접 던지는 예외)
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException e, HttpServletRequest request) {
        
        log.warn("비즈니스 예외 발생: {}", e.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.of(
                e.getErrorCode(),
                e.getMessage(),
                request.getRequestURI(),
                request.getMethod()
        );
        
        return ResponseEntity.status(e.getErrorCode().getStatus()).body(errorResponse);
    }
    
    /**
     * @Valid 검증 실패 처리 (@RequestBody)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e, HttpServletRequest request) {
        
        log.warn("검증 실패: {}", e.getMessage());
        
        List<ErrorResponse.FieldError> fieldErrors = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> ErrorResponse.FieldError.builder()
                        .field(error.getField())
                        .value(error.getRejectedValue())
                        .message(error.getDefaultMessage())
                        .build())
                .collect(Collectors.toList());
        
        ErrorResponse errorResponse = ErrorResponse.of(
                ErrorCode.VALIDATION_FAILED,
                fieldErrors,
                request.getRequestURI(),
                request.getMethod()
        );
        
        return ResponseEntity.badRequest().body(errorResponse);
    }
    
    /**
     * @Valid 검증 실패 처리 (@ModelAttribute)
     */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<ErrorResponse> handleBindException(
            BindException e, HttpServletRequest request) {
        
        log.warn("바인딩 검증 실패: {}", e.getMessage());
        
        List<ErrorResponse.FieldError> fieldErrors = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> ErrorResponse.FieldError.builder()
                        .field(error.getField())
                        .value(error.getRejectedValue())
                        .message(error.getDefaultMessage())
                        .build())
                .collect(Collectors.toList());
        
        ErrorResponse errorResponse = ErrorResponse.of(
                ErrorCode.VALIDATION_FAILED,
                fieldErrors,
                request.getRequestURI(),
                request.getMethod()
        );
        
        return ResponseEntity.badRequest().body(errorResponse);
    }
    
    /**
     * @PathVariable, @RequestParam 검증 실패
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException e, HttpServletRequest request) {
        
        log.warn("제약 조건 위반: {}", e.getMessage());
        
        List<ErrorResponse.FieldError> fieldErrors = e.getConstraintViolations()
                .stream()
                .map(violation -> ErrorResponse.FieldError.builder()
                        .field(getFieldName(violation))
                        .value(violation.getInvalidValue())
                        .message(violation.getMessage())
                        .build())
                .collect(Collectors.toList());
        
        ErrorResponse errorResponse = ErrorResponse.of(
                ErrorCode.VALIDATION_FAILED,
                fieldErrors,
                request.getRequestURI(),
                request.getMethod()
        );
        
        return ResponseEntity.badRequest().body(errorResponse);
    }
    
    /**
     * 필수 파라미터 누락
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(
            MissingServletRequestParameterException e, HttpServletRequest request) {
        
        log.warn("필수 파라미터 누락: {}", e.getMessage());
        
        String message = String.format("필수 파라미터 '%s'(%s)가 누락되었습니다", 
                                     e.getParameterName(), e.getParameterType());
        
        ErrorResponse errorResponse = ErrorResponse.of(
                ErrorCode.MISSING_PARAMETER,
                message,
                request.getRequestURI(),
                request.getMethod()
        );
        
        return ResponseEntity.badRequest().body(errorResponse);
    }
    
    /**
     * 파라미터 타입 불일치
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        
        log.warn("파라미터 타입 불일치: {}", e.getMessage());
        
        String message = String.format("파라미터 '%s'의 값 '%s'이(가) %s 타입과 맞지 않습니다", 
                                     e.getName(), e.getValue(), e.getRequiredType().getSimpleName());
        
        ErrorResponse errorResponse = ErrorResponse.of(
                ErrorCode.INVALID_PARAMETER_TYPE,
                message,
                request.getRequestURI(),
                request.getMethod()
        );
        
        return ResponseEntity.badRequest().body(errorResponse);
    }
    
    /**
     * JSON 파싱 오류
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(
            HttpMessageNotReadableException e, HttpServletRequest request) {
        
        log.warn("JSON 파싱 오류: {}", e.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.of(
                ErrorCode.INVALID_REQUEST,
                "요청 본문의 JSON 형식이 올바르지 않습니다",
                request.getRequestURI(),
                request.getMethod()
        );
        
        return ResponseEntity.badRequest().body(errorResponse);
    }
    
    /**
     * 지원하지 않는 HTTP 메서드
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        
        log.warn("지원하지 않는 HTTP 메서드: {}", e.getMessage());
        
        String message = String.format("%s 메서드는 지원하지 않습니다. 지원 메서드: %s", 
                                     e.getMethod(), String.join(", ", e.getSupportedMethods()));
        
        ErrorResponse errorResponse = ErrorResponse.of(
                ErrorCode.METHOD_NOT_ALLOWED,
                message,
                request.getRequestURI(),
                request.getMethod()
        );
        
        return ResponseEntity.status(405).body(errorResponse);
    }
    
    /**
     * 데이터베이스 제약 조건 위반
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException e, HttpServletRequest request) {
        
        log.error("데이터 무결성 위반: {}", e.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.of(
                ErrorCode.DATA_INTEGRITY_VIOLATION,
                request.getRequestURI(),
                request.getMethod()
        );
        
        return ResponseEntity.badRequest().body(errorResponse);
    }
    
    /**
     * 기타 모든 예외 (최후의 보루)
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(
            Exception e, HttpServletRequest request) {
        
        log.error("예상치 못한 오류 발생: ", e);
        
        ErrorResponse errorResponse = ErrorResponse.of(
                ErrorCode.INTERNAL_SERVER_ERROR,
                request.getRequestURI(),
                request.getMethod()
        );
        
        return ResponseEntity.internalServerError().body(errorResponse);
    }
    
    /**
     * ConstraintViolation에서 필드명 추출
     */
    private String getFieldName(ConstraintViolation<?> violation) {
        String propertyPath = violation.getPropertyPath().toString();
        String[] paths = propertyPath.split("\\.");
        return paths[paths.length - 1];
    }
}