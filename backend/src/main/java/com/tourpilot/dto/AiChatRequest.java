package com.tourpilot.dto;

import jakarta.validation.constraints.NotBlank;

public record AiChatRequest (
        @NotBlank String message
) {
}
