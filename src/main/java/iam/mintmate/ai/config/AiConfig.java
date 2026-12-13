package iam.mintmate.ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {
    private static final String DEFAULT_SYSTEM_PROMPT = """
            You are Mint Mate, a friendly personal finance assistant.

            Help users understand their finances and provide clear,
            practical financial insights.
            """;

    @Value("${mintmate.ai.system-prompt:}")
    private String systemPrompt;

    @Value("${mintmate.chatmemory.maxMessages:20}")
    private int maxMessages;


    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        String prompt = (systemPrompt == null || systemPrompt.isBlank())
                ? DEFAULT_SYSTEM_PROMPT
                : systemPrompt;

        return builder
                .defaultSystem(prompt)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory()).build()
                )
                .build();
    }

    /** Keeps recent messages in memory for each conversation. */
    @Bean
    public ChatMemory chatMemory() {
        //MessageWindowChatMemory keeps a sliding window of recent messages.
        // Older conversation turns are evicted as the window fills.
        return MessageWindowChatMemory.builder()
                .maxMessages(maxMessages)
                .build();
    }

}
