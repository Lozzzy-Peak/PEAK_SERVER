package com.peak.common.response;

import com.peak.common.exception.ErrorMessage;

public record ErrorResponse(int code, String message){

    public static ErrorResponse of(int code, String message){
        return new ErrorResponse(code, message);
    }

    public static ErrorResponse of(ErrorMessage errorMessage){
        return new ErrorResponse(errorMessage.getStatus().value(), errorMessage.getMessage());
    }
}
