package health.lifestyle.my.health_lifestyle.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import health.lifestyle.my.health_lifestyle.model.Chat;
import health.lifestyle.my.health_lifestyle.repository.ChatRepository;
import health.lifestyle.my.health_lifestyle.repository.MessageRepository;

@RestController
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private ChatRepository chatRepository;
    
    @Autowired
    private MessageRepository messageRepository;

    @PostMapping("/send")
    public ResponseEntity<?> sendChat(@RequestBody Chat chat) {
        try {
            chat.setDateTime(LocalDateTime.now());
            if (chat.getContext() == null || chat.getContext().isEmpty()) {
                throw new IllegalArgumentException("Message cannot be null or empty");
            }
            Chat savedChat = chatRepository.save(chat);
            return ResponseEntity.ok().body(savedChat);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error sending chat: " + e.getMessage());
        }
    }

    @GetMapping("/group/{groupId}")
    public ResponseEntity<?> getChatsByGroupId(@PathVariable int groupId) {
        try {
            List<Chat> chats = chatRepository.findByMessage_Group_GroupId(groupId);
            return ResponseEntity.ok().body(chats);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error retrieving chats: " + e.getMessage());
        }
    }
}