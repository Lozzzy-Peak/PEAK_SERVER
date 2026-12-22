package com.peak.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@Getter
public enum ErrorMessage {

    // 400 Bad Request
    INVALID_PARAMETER(HttpStatus.BAD_REQUEST, "유효하지 않은 요청 파라미터입니다."),

    // 401 Unauthorized
    INVALID_USER_HEADER(HttpStatus.UNAUTHORIZED, "유효하지 않은 사용자 요청입니다."),

    // 403 Forbidden
    INVALID_ACTIVE_TOKEN(HttpStatus.FORBIDDEN, "대기열을 통과하지 않았거나 입장 유효 시간이 만료되었습니다."),

    // 405 Method Not Allowed
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "허용되지 않은 HTTP 메서드입니다."),

    // 500 Internal Server Error
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다.");

    private final HttpStatus status;
    private final String message;
}
