package com.storeforge.dto;

/** Simple success / error body used by the API. */
public record ApiResponse(boolean success, String message) {
}
