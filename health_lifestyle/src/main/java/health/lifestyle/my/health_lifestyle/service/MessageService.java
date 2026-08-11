package health.lifestyle.my.health_lifestyle.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import health.lifestyle.my.health_lifestyle.model.Group;
import health.lifestyle.my.health_lifestyle.model.Message;
import health.lifestyle.my.health_lifestyle.model.User;
import health.lifestyle.my.health_lifestyle.model.UserResponse;
import health.lifestyle.my.health_lifestyle.repository.GroupRepository;
import health.lifestyle.my.health_lifestyle.repository.MessageRepository;
import health.lifestyle.my.health_lifestyle.repository.UserRepository;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepos;

    @Autowired
    private GroupRepository groupRepos;

    @Autowired
    private UserRepository userRepos;

    public List<Message> findAll() {
        return messageRepos.findAll();
    }

    public Message joinGroup(int groupId, int userId) {
        Group group = groupRepos.findById(groupId)
                                .orElseThrow(() -> new RuntimeException("Group not found"));
        User user = userRepos.findById(userId)
                             .orElseThrow(() -> new RuntimeException("User not found"));

        Message message = new Message();
        message.setGroup(group);
        message.setUser(user);
        message.setType("join");
        message.setContext(user.getUsername() + " joined the group."); // Include username in context
        message.setDateTime(LocalDateTime.now());

        return messageRepos.save(message);
    }

    public Message leaveGroup(int groupId, int userId) {
        Group group = groupRepos.findById(groupId)
                                .orElseThrow(() -> new RuntimeException("Group not found"));
        User user = userRepos.findById(userId)
                             .orElseThrow(() -> new RuntimeException("User not found"));

        Message message = new Message();
        message.setGroup(group);
        message.setUser(user);
        message.setType("leave");
        message.setContext(user.getUsername() + " left the group."); // Include username in context
        message.setDateTime(LocalDateTime.now());

        return messageRepos.save(message);
    }

    public Message sendMessage(int groupId, int userId, String context) {
        Group group = groupRepos.findById(groupId)
                                .orElseThrow(() -> new RuntimeException("Group not found"));
        User user = userRepos.findById(userId)
                             .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if the user has joined the group
        List<Message> joinMessages = messageRepos.findByGroupAndUserAndType(group, user, "join");
        List<Message> leaveMessages = messageRepos.findByGroupAndUserAndType(group, user, "leave");

        if (joinMessages.isEmpty() || (!leaveMessages.isEmpty() && leaveMessages.get(0).getDateTime().isAfter(joinMessages.get(0).getDateTime()))) {
            throw new RuntimeException("User must join the group before sending a message.");
        }

        Message message = new Message();
        message.setGroup(group);
        message.setUser(user);
        message.setType("message");
        message.setContext(user.getUsername() + ": " + context); // Include username in context
        message.setDateTime(LocalDateTime.now());

        return messageRepos.save(message);
    }
    
    public List<Message> getAllUsersByType(String type) {
        // Fetch messages of a specific type (e.g., join or leave)
        return messageRepos.findByType(type);
    }

}