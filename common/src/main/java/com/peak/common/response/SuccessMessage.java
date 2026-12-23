package com.peak.common.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum SuccessMessage {

    SEAT_TEMP_RESERVED(HttpStatus.OK, "좌석 임시 선점이 완료되었습니다.");

    private final HttpStatus status;
    private final String message;
}
