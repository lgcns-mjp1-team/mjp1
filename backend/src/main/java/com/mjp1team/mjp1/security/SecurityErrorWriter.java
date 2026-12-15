package com.mjp1team.mjp1.security;

import com.mjp1team.mjp1.exception.ErrorCode;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

final class SecurityErrorWriter {

    private SecurityErrorWriter() {}

    static void write(HttpServletResponse response, ErrorCode errorCode) throws IOException {
        response.setStatus(errorCode.getStatus().value());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(
                "{\"success\":false,\"error\":{\"code\":\"%s\",\"message\":\"%s\"}}"
                        .formatted(errorCode.name(), errorCode.getMessage()));
    }
}