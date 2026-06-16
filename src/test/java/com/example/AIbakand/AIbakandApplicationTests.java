package com.example.AIbakand;

import com.example.AIbakand.service.ChatService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;



@SpringBootTest
class AIbakandApplicationTests {



	@Autowired
	private ChatService chatService;



	@Test
	void contextLoads() {



		// // Avoid calling external LLM during unit test; only verify Spring context loads.
		// System.out.println("context loaded");
 
		String response = chatService.generateResponse("Python is dyanamic content code laguges ? ");
		System.out.println(response);

	}

}
