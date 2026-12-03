package com.storeforge.dto;

public record BuildCreatedResponse(boolean success, Long buildId, String message) {
}
