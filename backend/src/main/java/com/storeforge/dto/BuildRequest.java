package com.storeforge.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import java.util.List;

public record BuildRequest(
        @NotBlank(message = "Project name is required")
        @Pattern(regexp = "^$|^[A-Za-z][A-Za-z0-9_-]{0,49}$",
                message = "Project name must start with a letter and use only letters, digits, - or _ (max 50)")
        String projectName,

        @NotEmpty(message = "Select at least one module")
        List<String> selectedModules) {
}
