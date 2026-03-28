package com.bank.eip.api;

import java.time.OffsetDateTime;
import java.util.List;

public record ErrorResponse(
    String code,
    String message,
    OffsetDateTime timestamp,
    List<String> details
) {
    public static ErrorResponse of(String code, String message, List<String> details) {
        return new ErrorResponse(code, message, OffsetDateTime.now(), details);
    }
}
