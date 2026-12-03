package com.storeforge.dto;

import java.time.Instant;
import java.util.List;

public record BuildResponse(Long buildId, String projectName, List<String> selectedModules,
                            String status, Instant createdAt) {
}
