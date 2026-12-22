package iam.mintmate.ai.common;

import iam.mintmate.ai.ai.AiAssistantService;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import java.util.ArrayList;
import java.util.List;

/**
 * This class is a request-scoped context for collecting financial data returned by AI tool executions.
 *
 * <p>Each HTTP request receives its own instance, ensuring that tool results remain
 * isolated between concurrent requests.
 *
 * <p>The AI tool implementations store their actual results in this context while
 * executing. After the AI interaction completes, {@link AiAssistantService} retrieves the
 * collected data and includes it in the API response.
 *
 * <p>This allows the application to preserve the original financial data returned
 * by Java services, while the LLM focuses on generating conversational responses,
 * insights and recommendations.
 */
@Component
@RequestScope // means each HTTP request gets its own instance, so concurrent users won't share financial results.
public class FinancialDataContext {

    private final List<FinancialData> data = new ArrayList<>();

    public void add(String type, Object value) {
        data.add(new FinancialData(type, value));
    }

    public List<FinancialData> getAll() {
        return List.copyOf(data);
    }
}