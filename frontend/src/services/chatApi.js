const BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";

async function graphqlRequest(query, variables = {}) {
    const response = await fetch(`${BASE_URL}/graphql`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ query, variables }),
    });

    if (!response.ok) {
        throw new Error(`HTTP error: ${response.status}`);
    }

    const result = await response.json();
    if (result.errors && result.errors.length > 0) {
        throw new Error(result.errors[0].message);
    }

    return result.data;
}

export async function fetchChatHistoryGraphQL() {
    const query = `
    query {
      chatHistory {
        id
        role
        content
        timestamp
      }
    }
  `;
    const data = await graphqlRequest(query);
    return data.chatHistory;
}

export async function sendMessageGraphQL(message) {
    const query = `
    mutation SendMessage($message: String!) {
      sendMessage(message: $message) {
        userMessage {
          id
          role
          content
          timestamp
        }
        assistantMessage {
          id
          role
          content
          timestamp
        }
      }
    }
  `;
    const data = await graphqlRequest(query, { message });
    return data.sendMessage;
}

export async function fetchChatHistoryRest() {
    const response = await fetch(`${BASE_URL}/api/chat/history`);
    if (!response.ok) {
        throw new Error(`HTTP error: ${response.status}`);
    }
    return response.json();
}

export async function sendMessageRest(message) {
    const response = await fetch(`${BASE_URL}/api/chat`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ message }),
    });
    if (!response.ok) {
        throw new Error(`HTTP error: ${response.status}`);
    }
    return response.json();
}
export async function clearChatHistoryRest() {
    const response = await fetch(`${BASE_URL}/api/chat/history`, {
        method: "DELETE",
    });
    if (!response.ok) {
        throw new Error(`HTTP error: ${response.status}`);
    }
}