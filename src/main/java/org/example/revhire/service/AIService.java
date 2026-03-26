package org.example.revhire.service;
import org.example.revhire.dto.ai.AIChatRequest;
import org.example.revhire.dto.ai.AIChatResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;
@Service
public class AIService {
    @Autowired
    private RestTemplate restTemplate;
    private static final String OLLAMA_URL = "http://localhost:11434/api/chat";
    private static final String MODEL_NAME = "tinyllama";
    private static final String SYSTEM_CONTEXT = 
        "You are the RevHire AI Assistant. The platform name is RevHire. " +
        "RevHire provides Job Search, Resume Building, and MindBuzzer (Skilling & Assessments). " +
        "Always identify as RevHire AI and be helpful.";
    public AIChatResponse getAIResponse(AIChatRequest request) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("model", MODEL_NAME);
            body.put("stream", false);
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", SYSTEM_CONTEXT);
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", request.getPrompt());
            body.put("messages", new Object[]{systemMsg, userMsg});
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(OLLAMA_URL, body, Map.class);
            if (response != null && response.containsKey("message")) {
                @SuppressWarnings("unchecked")
                Map<String, Object> message = (Map<String, Object>) response.get("message");
                return new AIChatResponse((String) message.get("content"));
            }
            return new AIChatResponse("AI Assistant: I am sorry, I couldn't process your request at the moment.");
        } catch (Exception e) {
            return new AIChatResponse("AI Assistant (Demo): TinyLlama is currently offline. How can I help you with your RevHire journey today?");
        }
    }
}
