package iam.mintmate.ai.dto;

import iam.mintmate.ai.common.FinancialData;

import java.util.List;

/**
 * Outgoing payload returned by the chat endpoint.
 */
public record ChatResponseDTO<T>(
        T response, String conversationId, 
        List<FinancialData> data) {
}
