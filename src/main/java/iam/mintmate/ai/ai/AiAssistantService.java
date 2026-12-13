package iam.mintmate.ai.ai;

import iam.mintmate.ai.dto.ChatRequestDTO;
import iam.mintmate.ai.dto.ChatResponseDTO;
import iam.mintmate.ai.transaction.TransactionTools;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Thin application service that forwards user messages to the configured AI chat client.
 * The service keeps the rest of the codebase insulated from the client API details.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AiAssistantService {

    private final ChatClient chatClient;
    private final TransactionTools transactionTools;

    /** Starts or continues a conversation and returns its ID with the reply. */
    public ChatResponseDTO chat(ChatRequestDTO request) {
        String conversationId = request.conversationId() == null ? generateNewConversationId() : request.conversationId();
        long startTime = System.currentTimeMillis();
        log.info("Processing AI chat request");

        String response = chatClient.prompt()
                .advisors(advisor -> advisor.param(
                        ChatMemory.CONVERSATION_ID, conversationId)) // tells Spring AI which conversation's history to use
                .user(request.message())
                .tools(transactionTools)
                .call()
                .content();

        long durationMs = System.currentTimeMillis() - startTime;
        log.info("Completed AI chat request in {} ms", durationMs);
        return new ChatResponseDTO(response, conversationId);
    }

    /** UUIDv7 stores Unix milliseconds in the high 48 bits (RFC 9562). */
    private static String generateNewConversationId() {
        UUID random = UUID.randomUUID();
        long high = (System.currentTimeMillis() << 16) | 0x7000L | (random.getMostSignificantBits() & 0xFFFL);
        return new UUID(high, random.getLeastSignificantBits()).toString();
    }
}
