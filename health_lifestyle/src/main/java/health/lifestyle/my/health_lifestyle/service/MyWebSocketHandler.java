package health.lifestyle.my.health_lifestyle.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import health.lifestyle.my.health_lifestyle.model.Chat;
import health.lifestyle.my.health_lifestyle.model.Group;
import health.lifestyle.my.health_lifestyle.model.Message;
import health.lifestyle.my.health_lifestyle.model.User;
import health.lifestyle.my.health_lifestyle.repository.ChatRepository;
import health.lifestyle.my.health_lifestyle.repository.GroupRepository;
import health.lifestyle.my.health_lifestyle.repository.UserRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Component
public class MyWebSocketHandler extends TextWebSocketHandler {

    private final ChatRepository chatRepository;
    private final UserRepository userRepository;
    private final GroupRepository groupRepository;

    private static final Set<WebSocketSession> sessions = Collections.synchronizedSet(new HashSet<>());

    // Constructor injection for both repositories
    public MyWebSocketHandler(ChatRepository chatRepository, UserRepository userRepository, GroupRepository groupRepository) {
        this.chatRepository = chatRepository;
        this.userRepository = userRepository;
        this.groupRepository = groupRepository; 
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
        System.out.println("New WebSocket connection established: " + session.getId());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session);
        System.out.println("WebSocket connection closed: " + session.getId());
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            // Log the received message
            System.out.println("Received WebSocket message: " + message.getPayload());

            // Configure ObjectMapper to handle Java 8 date/time types
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.registerModule(new JavaTimeModule());
            objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

            // Deserialize the JSON message to a Chat object
            Chat chat = objectMapper.readValue(message.getPayload(), Chat.class);

            // Fetch and validate user information
            Message chatMessage = chat.getMessage();
            if (chatMessage != null) {
                User user = chatMessage.getUser();
                if (user != null && user.getUserId() > 0) {
                    Optional<User> fullUserOpt = userRepository.findById(user.getUserId());
                    fullUserOpt.ifPresent(chatMessage::setUser);
                }

                // Fetch and validate group information
                Group group = chatMessage.getGroup();
                if (group != null && group.getGroupId() > 0) {
                    Optional<Group> fullGroupOpt = groupRepository.findById(group.getGroupId());
                    if (fullGroupOpt.isPresent()) {
                        Group fullGroup = fullGroupOpt.get();
                        chatMessage.setGroup(fullGroup);  // Set the fully loaded group with the name
                        chat.setMessage(chatMessage);  // Ensure the Chat object also has the updated message with the group
                    } else {
                        session.sendMessage(new TextMessage("{\"error\": \"Invalid group ID\"}"));
                        return;
                    }
                }
            }

            // Set the current date and time
            chat.setDateTime(LocalDateTime.now());

            // Save the chat to the database
            chatRepository.save(chat);

            // Serialize chat object to JSON
            String chatJson = objectMapper.writeValueAsString(chat);
            System.out.println("Sending JSON: " + chatJson);

            // Broadcast the message
            broadcastMessage(chatJson);

            System.out.println("Chat saved and broadcasted successfully.");

        } catch (Exception e) {
            e.printStackTrace();
            session.sendMessage(new TextMessage("{\"error\": \"Error processing message: " + e.getMessage() + "\"}"));
        }
    }

    private void broadcastMessage(String message) {
        synchronized (sessions) {
            for (WebSocketSession session : sessions) {
                try {
                    if (session.isOpen()) {
                        session.sendMessage(new TextMessage(message));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
