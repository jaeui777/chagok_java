package com.example.chagok.config.error;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice 
public class GlobalExceptionHandler {
    // 공통 응답 생성
    private ResponseEntity<ApiErrorResponse> build(HttpStatus status, String message, HttpServletRequest request) {
        ApiErrorResponse body = new ApiErrorResponse(status.value(), status.name(), message, request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }

    // 400, 401, 403, 404, 409 등 컨트롤러·서비스에서 발생하는 예외
    // 기존 서비스 코드는 냅두고 응답 모양만 바꾸기
    @ExceptionHandler(ResponseStatusException.class) // ResponseStatusException 예외가 나면 실행할 부분
    public ResponseEntity<ApiErrorResponse> handleResponseStatus(ResponseStatusException e, HttpServletRequest request){
        return build(HttpStatus.valueOf(e.getStatusCode().value()), e.getReason(), request);
    }

    // 필수 쿼리 파라미터 누락 시
    // 예: get_member인데 memberId 누락
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingParam(MissingServletRequestParameterException e, HttpServletRequest request){
        return build(HttpStatus.BAD_REQUEST, e.getParameterName() + " 값이 필요합니다.", request);
    }

    // 파라미터 타입 오류
    // 예: /get_member?memberId=abx -> id 값에 문자열 등 잘못된 값 기입
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, e.getName() + " 값의 형식이 올바르지 않습니다.", request);
    }

    // 요청 body JSON 형식 오류 
    // 예: 쉼표 누락, enum에 없는 값 "grade": "GOLD"
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleNotReadable(HttpMessageNotReadableException e, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "요청 본문(JSON) 형식이 올바르지 않습니다.", request);
    }


}
