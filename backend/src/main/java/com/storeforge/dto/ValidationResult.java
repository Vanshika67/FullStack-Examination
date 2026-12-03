package com.storeforge.dto;

import java.util.List;

public record ValidationResult(boolean valid, List<String> missingDependencies, String message) {
}
