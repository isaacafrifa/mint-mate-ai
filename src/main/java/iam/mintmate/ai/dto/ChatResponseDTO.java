package iam.mintmate.ai.dto;

/**
 * Outgoing payload returned by the chat endpoint.
 */
public record ChatResponseDTO(String response, String conversationId) {
}
