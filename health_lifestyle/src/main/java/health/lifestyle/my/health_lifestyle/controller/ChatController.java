package health.lifestyle.my.health_lifestyle.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import health.lifestyle.my.health_lifestyle.model.Chat;
import health.lifestyle.my.health_lifestyle.model.Message;
import health.lifestyle.my.health_lifestyle.repository.ChatRepository;
import health.lifestyle.my.health_lifestyle.repository.MessageRepository;

@RestController
@RequestMapping("chat")
public class ChatController {

    @Autowired
    private ChatRepository chatRepository;
    
    @Autowired
    private MessageRepository messageRepository;

    @PostMapping("/send")
    public ResponseEntity<?> sendChat(@RequestBody Chat chat) {
        try {
            // Validate the context
            if (chat.getContext() == null || chat.getContext().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Message cannot be null or empty");
            }

            // Ensure the message exists and load the full Message object with associated User and Group
            Optional<Message> messageOptional = messageRepository.findById(chat.getMessage().getMessageId());
            if (!messageOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Message not found");
            }

            Message message = messageOptional.get();

            // Set the loaded Message object to Chat
            chat.setMessage(message);

            // Set the current date and time
            chat.setDateTime(LocalDateTime.now());

            // Save the chat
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
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error retrieving chats: " + e.getMessage());
        }
    }

    @GetMapping("/message/{messageId}")
    public ResponseEntity<?> getChatsByMessageId(@PathVariable Integer messageId) {
        try {
            // Ensure messageId is not null and is a valid integer
            if (messageId == null || messageId <= 0) {
                return new ResponseEntity<>("Invalid messageId provided.", HttpStatus.BAD_REQUEST);
            }

            // Fetch chats from repository
            List<Chat> chats = chatRepository.findByMessage_MessageId(messageId);

            // Check if chats are found
            if (chats.isEmpty()) {
                return new ResponseEntity<>("No chats found for the provided messageId.", HttpStatus.NOT_FOUND);
            }

            // Return the list of chats
            return ResponseEntity.ok().body(chats);
        } catch (Exception e) {
            e.printStackTrace();
            // Return a detailed error message
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error retrieving chats: " + e.getMessage());
        }
    }
    
    @DeleteMapping("/{chatId}")
    public ResponseEntity<?> deleteChatById(@PathVariable int chatId) {
        try {
            Optional<Chat> chat = chatRepository.findById(chatId);
            if (!chat.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Chat not found");
            }

            chatRepository.deleteById(chatId);
            return ResponseEntity.ok().body("Chat deleted successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error deleting chat: " + e.getMessage());
        }
    }
}
