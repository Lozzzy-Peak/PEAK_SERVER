package com.peak.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SuccessStatusResponse<T>(int code, String message, T data) {

    public static SuccessStatusResponse<Void> of(SuccessMessage successMessage) {
        return new SuccessStatusResponse<>(
                successMessage.getStatus().value(),
                successMessage.getMessage(),
                null
        );
    }

    public static <T> SuccessStatusResponse<T> of(SuccessMessage successMessage, T data) {
        return new SuccessStatusResponse<>(
                successMessage.getStatus().value(),
                successMessage.getMessage(),
                data
        );
    }
}