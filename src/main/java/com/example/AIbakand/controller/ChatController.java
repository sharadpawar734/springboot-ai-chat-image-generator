package com.example.AIbakand.controller;

import com.example.AIbakand.payload.CricketResponse;
import com.example.AIbakand.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    // GET http://localhost:9090/api/v1/chat?inputText=hello
    @GetMapping
    public ResponseEntity<String> generateResponse(
            @RequestParam String inputText) {
        String response = chatService.generateResponse(inputText);
        return ResponseEntity.ok(response);
    }

    // GET http://localhost:9090/api/v1/chat/stream?inputText=hello
    @GetMapping("/stream")
    public Flux<String> streamResponse(
            @RequestParam(value = "inputText") String inputText) {
        return chatService.streamResponse(inputText);
    }

    // GET http://localhost:9090/api/v1/chat/images?ImagesDescription=a cat&size=512x512
    // ✅ Returns actual JPEG image bytes directly — viewable in browser/Postman
    @GetMapping("/images")
    public ResponseEntity<byte[]> generateImages(
            @RequestParam("ImagesDescription") String imageDesc,
            @RequestParam(value = "size", required = false, defaultValue = "512x512") String size)
            throws IOException {

        byte[] imageBytes = chatService.generateImage(imageDesc, size);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);

        return ResponseEntity.ok()
                .headers(headers)
                .body(imageBytes);
    }

    // GET http://localhost:9090/api/v1/chat/cricket?inputText=Who won the 2011 World Cup?
    @GetMapping("/cricket")
    public ResponseEntity<CricketResponse> generateCricketResponse(
            @RequestParam String inputText) {
        CricketResponse response = chatService.generateCricketResponse(inputText);
        return ResponseEntity.ok(response);
    }
}