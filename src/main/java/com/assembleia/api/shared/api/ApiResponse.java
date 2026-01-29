package com.assembleia.api.shared.api;

public record ApiResponse<T>(T data, PageMeta meta, Links links) {
}
