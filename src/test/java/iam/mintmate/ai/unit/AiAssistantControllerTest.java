package iam.mintmate.ai.unit;

import iam.mintmate.ai.ai.AiAssistantController;
import iam.mintmate.ai.ai.AiAssistantService;
import iam.mintmate.ai.dto.AssistantOutput;
import iam.mintmate.ai.dto.ChatRequestDTO;
import iam.mintmate.ai.dto.ChatResponseDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class AiAssistantControllerTest {

    @Mock
    private AiAssistantService service;

    @InjectMocks
    private AiAssistantController controller;

    @Test
    void returnsStructuredResponseFromService() {
        // Given
        var request = new ChatRequestDTO("Hello", null);
        var output = new AssistantOutput("Hi", List.of(), List.of(), List.of());
        var expected = new ChatResponseDTO<>(output, "conversation-id", List.of());
        given(service.chat(request)).willReturn(expected);

        // When
        var response = controller.chat(request);

        // Then
        then(service).should().chat(request);
        assertEquals(expected, response);
    }
}
