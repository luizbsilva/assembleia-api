package com.assembleia.api.shared.api;

import java.util.List;

public record ApiErrorResponse(ApiError error) {

    public record ApiError(String code, String message, List<ApiErrorDetail> details, String traceId) {
    }

    public record ApiErrorDetail(String field, String issue) {
    }
}
