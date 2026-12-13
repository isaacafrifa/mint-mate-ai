package iam.mintmate.ai.unit;

import iam.mintmate.ai.ai.AiAssistantController;
import iam.mintmate.ai.ai.AiAssistantService;
import iam.mintmate.ai.dto.ChatRequestDTO;
import iam.mintmate.ai.transaction.TransactionTools;
import org.junit.jupiter.api.Test;

import org.springframework.ai.chat.client.ChatClient;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.when;

class AiAssistantControllerTest {
    @Test
    void generatesDistinctIdsAndReusesTheIdForFollowUps() {
        var client = mock(ChatClient.class);
        var prompt = mock(ChatClient.ChatClientRequestSpec.class, RETURNS_SELF);
        var result = mock(ChatClient.CallResponseSpec.class);
        when(client.prompt()).thenReturn(prompt);
        when(prompt.call()).thenReturn(result);
        when(result.content()).thenReturn("Hi");
        var service = new AiAssistantService(client, mock(TransactionTools.class));
        var controller = new AiAssistantController(service);
        var first = controller.chat(new ChatRequestDTO("Hello", null));
        var second = controller.chat(new ChatRequestDTO("Hello", null));
        var reply = controller.chat(new ChatRequestDTO("Continue", first.conversationId()));

        UUID id = UUID.fromString(first.conversationId());
        assertEquals(7, id.version());
        assertEquals(2, id.variant());
        assertNotEquals(first.conversationId(), second.conversationId());
        assertEquals(first.conversationId(), reply.conversationId());
        assertEquals("Hi", reply.response());
    }
}
