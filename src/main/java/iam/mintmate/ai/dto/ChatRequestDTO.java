package iam.mintmate.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Omit conversationId to start a chat or reuse the returned ID to continue it.
 */
public record ChatRequestDTO(
        @NotBlank String message,
        @Pattern(regexp = "[0-9a-f]{8}-[0-9a-f]{4}-[47][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}")
        String conversationId
) {
}
