package com.example.AIbakand.service;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.StreamingChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import com.example.AIbakand.payload.CricketResponse;
import org.springframework.web.client.RestTemplate;
import reactor.core.publisher.Flux;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@Service
public class ChatService {

    @Autowired
    private ChatModel chatModel;

    @Autowired(required = false)
    private StreamingChatModel streamingChatModel;

    @Value("${huggingface.api.token}")
    private String hfToken;

    // 1. Simple Chat
    public String generateResponse(String inputText) {
        return chatModel.call(inputText);
    }

    // 2. Streaming Chat
    public Flux<String> streamResponse(String inputText) {
        return chatModel.stream(inputText);
    }


    // 3. Image Generation via HuggingFace FLUX
    public byte[] generateImage(String imageDesc, String size) {

        RestTemplate restTemplate = new RestTemplate();

        String url = "https://router.huggingface.co/hf-inference/models/black-forest-labs/FLUX.1-schnell";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(hfToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        // ✅ Tell HuggingFace to return image/jpeg bytes
        headers.setAccept(List.of(MediaType.IMAGE_JPEG));

        // Parse size like "512x512"
        int width = 512;
        int height = 512;
        try {
            String[] parts = size.toLowerCase().split("x");
            if (parts.length == 2) {
                width = Integer.parseInt(parts[0].trim());
                height = Integer.parseInt(parts[1].trim());
            }
        } catch (Exception ignored) {}

        String body = """
                {
                  "inputs": "%s",
                  "parameters": {
                    "width": %d,
                    "height": %d
                  }
                }
                """.formatted(imageDesc.replace("\"", "\\\""), width, height);

        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        ResponseEntity<byte[]> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                byte[].class   // ✅ Raw image bytes returned directly
        );

        byte[] imageBytes = response.getBody();

        if (imageBytes == null || imageBytes.length == 0) {
            throw new IllegalStateException("HuggingFace returned empty image bytes.");
        }

        return imageBytes;
    }

    // 4. Cricket Bot (Structured JSON Response)
    public CricketResponse generateCricketResponse(String inputText) {
        String promptString = "As a cricket expert. Ans this question: " + inputText +
                ". If the above question is not related to cricket, generate one joke saying this question is out of context." +
                " Give me the JSON response that must contain 'content' as key and your response as value." +
                " Return ONLY raw JSON, no markdown, no backticks.";

        ChatResponse cricketResponse = chatModel.call(new Prompt(promptString));

        String responseString = cricketResponse.getResult().getOutput().getText();

        // Strip markdown code fences if model wraps in ```json ... ```
        responseString = responseString
                .replaceAll("(?s)```json\\s*", "")
                .replaceAll("(?s)```\\s*", "")
                .trim();

        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readValue(responseString, CricketResponse.class);
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Failed to parse cricket response JSON: " + responseString, e
            );
        }
    }

    // 5. Utility — Prompt Templates
    public String loadpromptTemplate(String fileName) throws IOException {
        Path filePath = new ClassPathResource(fileName).getFile().toPath();
        return Files.readString(filePath);
    }

    private String putValuesInPromptTemplate(String template, Map<String, String> values) {
        String result = template;
        for (Map.Entry<String, String> entry : values.entrySet()) {
            String placeholder = "{{" + entry.getKey() + "}}";
            result = result.replace(placeholder, entry.getValue());
        }
        return result;
    }
}