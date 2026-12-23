# Structured output

Structured output applies only to the `response` field of `POST /api/ai/chat`.
Spring AI converts the LLM’s reply into an `AssistantOutput` object so clients
can display the message, insights, recommendations, and suggested questions
separately.

We added the top-level `data` array independently of structured output to keep
**Java services as the source of truth for financial values**. Java populates
this array directly from tool results. If the assistant’s wording conflicts
with a value in `data`, use the value in `data`.

## How the chat response is built

```mermaid
flowchart LR
    A[Structured LLM reply] -->|response| R[Chat response]
    B[Tool results] -->|data| R
    C[Conversation ID] -->|conversationId| R
```

## Example

For “How much did I spend on groceries in October?”, the client can display
`response.message` in the chat and use the numeric total from `data` in a chart.

```json
{
  "response": {
    "message": "You spent €60.75 on groceries in October.",
    "insights": [],
    "recommendations": [],
    "suggestedQuestions": ["How much did I spend on groceries in September?"]
  },
  "conversationId": "019a1234-5678-7000-8000-123456789abc",
  "data": [
    { "type": "CATEGORY_AMOUNT", "data": 60.75 }
  ]
}
```

## How to read each field

- **`response`** contains the reply Spring AI converts with
  `.entity(AssistantOutput.class)`. The field descriptions ask the LLM to
  suggest up to three follow-up questions and use empty arrays when a
  section does not apply.
- **`data`** contains the results that [transaction tools](./tool-calling.md)
  recorded in `FinancialDataContext` during this HTTP request. Each entry’s
  `type` identifies its `data` value. `CATEGORY_AMOUNT` carries a numeric total
  and `LARGEST_TRANSACTIONS` carries a list of transaction summaries.
  If no results were recorded, the array is empty.
- **`conversationId`** identifies the conversation. Reuse it for
  [follow-up messages](./chat-memory.md). Each request gets a fresh
  `FinancialDataContext`, even within the same conversation.
