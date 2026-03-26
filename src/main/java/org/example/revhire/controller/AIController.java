package org.example.revhire.controller;
import org.example.revhire.dto.ai.AIChatRequest;
import org.example.revhire.dto.ai.AIChatResponse;
import org.example.revhire.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AIController {
    @Autowired
    private AIService aiService;
    @PostMapping("/chat")
    public ResponseEntity<AIChatResponse> chat(@RequestBody AIChatRequest request) {
        return ResponseEntity.ok(aiService.getAIResponse(request));
    }
}
