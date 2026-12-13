# Chat memory

Chat memory lets Mint Mate answer follow-up questions using recent messages from the same conversation. For example, after asking about spending last month, you can ask “How much of that was groceries?” without repeating the date range.

## Start or continue a chat

Send a message to `POST /api/ai/chat` without a `conversationId` to start a new conversation. The service generates a UUIDv7 and returns it as a string alongside `response`. Send that same ID with each follow-up. The endpoint accepts lowercase UUIDv4 and UUIDv7 strings.

```json
{
  "message": "How much of that was groceries?",
  "conversationId": "01942f86-4a00-735b-9c1e-49bfa225e4a1"
}
```

## How memory works

```mermaid
sequenceDiagram
    participant App
    participant Service as AiAssistantService
    participant Advisor as MessageChatMemoryAdvisor
    participant Memory as MessageWindowChatMemory
    participant Model
    App->>Service: Message and optional conversation ID
    Service->>Service: Reuse ID or generate UUIDv7
    Service->>Advisor: Pass message and ID through ChatClient
    Advisor->>Memory: Load history for this ID
    Memory-->>Advisor: Recent messages
    Advisor->>Memory: Store user message
    Advisor->>Model: Send history and current message
    Model-->>Advisor: Reply
    Advisor->>Memory: Store reply
    Advisor-->>Service: Reply
    Service-->>App: Response and conversation ID
```

## Limits

- `mintmate.chatmemory.maxMessages` in `application.yaml` defaults to 20 messages per conversation. User messages and assistant replies each count toward the limit.
- Each application instance keeps its own history in memory. Restarting the instance clears that history.
- The conversation ID selects the history. The service does not verify conversation ownership.
