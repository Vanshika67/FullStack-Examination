package com.storeforge.dto;

import java.util.List;

public record ModuleResponse(String id, String name, String description, List<String> dependencies) {
}
