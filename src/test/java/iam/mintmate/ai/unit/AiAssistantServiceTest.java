package iam.mintmate.ai.unit;

import iam.mintmate.ai.ai.AiAssistantService;
import iam.mintmate.ai.common.FinancialData;
import iam.mintmate.ai.common.FinancialDataContext;
import iam.mintmate.ai.dto.AssistantOutput;
import iam.mintmate.ai.dto.ChatRequestDTO;
import iam.mintmate.ai.transaction.TransactionTools;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class AiAssistantServiceTest {

    @Mock
    private ChatClient client;

    @Mock(answer = Answers.RETURNS_SELF)
    private ChatClient.ChatClientRequestSpec prompt;

    @Mock
    private ChatClient.CallResponseSpec result;

    @Mock
    private TransactionTools transactionTools;

    @Mock
    private Clock clock;

    @Mock
    private FinancialDataContext financialDataContext;

    @InjectMocks
    private AiAssistantService service;

    @Test
    void generatesDistinctIdsAndReusesTheIdForFollowUps() {
        // Given
        var output = new AssistantOutput("Hi", List.of(), List.of(), List.of("How much did I spend?"));
        var data = List.of(new FinancialData("CATEGORY_AMOUNT", new BigDecimal("60.75")));
        given(financialDataContext.getAll()).willReturn(data);
        given(client.prompt()).willReturn(prompt);
        given(prompt.call()).willReturn(result);
        given(result.entity(AssistantOutput.class)).willReturn(output);

        // When
        var first = service.chat(new ChatRequestDTO("Hello", null));
        var second = service.chat(new ChatRequestDTO("Hello", null));
        var reply = service.chat(new ChatRequestDTO("Continue", first.conversationId()));

        // Then
        UUID id = UUID.fromString(first.conversationId());
        assertEquals(7, id.version());
        assertEquals(2, id.variant());
        assertNotEquals(first.conversationId(), second.conversationId());
        assertEquals(first.conversationId(), reply.conversationId());
        assertEquals(output, reply.response());
        assertEquals(data, reply.data());
    }
}
