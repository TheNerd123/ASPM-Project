// Defines and validates the name and operating system sent when a client registers.
package com.teamvoid.aspm.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterScanningClientRequest(
        @NotBlank(message = "name is required")
        @Size(max = 100, message = "name must not exceed 100 characters")
        String name,

        @NotBlank(message = "operatingSystem is required")
        @Size(max = 50, message = "operatingSystem must not exceed 50 characters")
        String operatingSystem
) {
}
