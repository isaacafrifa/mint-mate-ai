package iam.mintmate.ai.dto;

/**
 * Outgoing payload returned by the chat endpoint.
 */
public record ChatResponseDTO<T>(
        T response, String conversationId) {
}
