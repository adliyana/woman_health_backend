package health.lifestyle.my.health_lifestyle.controller;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import health.lifestyle.my.health_lifestyle.model.Chat;
import health.lifestyle.my.health_lifestyle.repository.ChatRepository;

@Controller
public class WebSocketChatController {

	@Autowired
    private ChatRepository chatRepository;

    @MessageMapping("/chat.send")
    @SendTo("/topic/public")
    public Chat send(@Payload Chat chat) {
        chat.setDateTime(LocalDateTime.now()); // Set the time the message was received
        Chat savedChat = chatRepository.save(chat); // Save chat to database
        return savedChat; // Broadcast saved chat
    }
}