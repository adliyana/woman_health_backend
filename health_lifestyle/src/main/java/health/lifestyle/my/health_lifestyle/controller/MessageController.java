package health.lifestyle.my.health_lifestyle.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import health.lifestyle.my.health_lifestyle.model.Group;
import health.lifestyle.my.health_lifestyle.model.Message;
import health.lifestyle.my.health_lifestyle.model.User;
import health.lifestyle.my.health_lifestyle.model.UserResponse;
import health.lifestyle.my.health_lifestyle.repository.GroupRepository;
import health.lifestyle.my.health_lifestyle.repository.MessageRepository;
import health.lifestyle.my.health_lifestyle.repository.UserRepository;
import health.lifestyle.my.health_lifestyle.service.MessageService;

@RestController
@RequestMapping("/message")
public class MessageController {

    @Autowired
    private MessageService messageService;
    
    @Autowired
    private GroupRepository groupRepos;
    
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MessageRepository messageRepository;
    
    @GetMapping
    public List<Message> getMessage() {
        return messageService.findAll();
    }

    @PostMapping("/join/{groupId}/{userId}")
    public ResponseEntity<?> joinGroup(@PathVariable int groupId, @PathVariable int userId) {
        try {
            Message message = messageService.joinGroup(groupId, userId);
            return ResponseEntity.ok().body(message);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error joining group: " + e.getMessage());
        }
    }

    @PutMapping("/leave/{groupId}/{userId}")
    public ResponseEntity<?> leaveGroup(@PathVariable int groupId, @PathVariable int userId) {
        try {
            Message message = messageService.leaveGroup(groupId, userId);
            return ResponseEntity.ok().body(message);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error leaving group: " + e.getMessage());
        }
    }

//    @PostMapping("/send/{groupId}/{userId}")
//    public Message sendMessage(@PathVariable int groupId, @PathVariable int userId, @RequestBody String context) {
//        return messageService.sendMessage(groupId, userId, context);
//    }

    @GetMapping("/{groupId}")
    public ResponseEntity<?> getGroupById(@PathVariable Integer groupId) {
        try {
            Group group = groupRepos.findById(groupId).orElse(null);
            if (group == null) {
                return new ResponseEntity<>("Group not found", HttpStatus.NOT_FOUND);
            }
            return ResponseEntity.ok().body(group);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving group: " + e.getMessage());
        }
    }

    @PostMapping("/create")
    public ResponseEntity<?> createMessage(@RequestBody Message message) {
        try {
            message.setDateTime(LocalDateTime.now());
            Message savedMessage = messageRepository.save(message);
            return ResponseEntity.ok().body(savedMessage);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error creating message: " + e.getMessage());
        }
    }
    
    @GetMapping("/{groupId}/{userId}")
    public ResponseEntity<?> getMessagesByGroupAndUser(@PathVariable Integer groupId, @PathVariable Integer userId) {
        try {
            Group group = groupRepos.findById(groupId).orElse(null);
            User user = userRepository.findById(userId).orElse(null);

            if (group == null || user == null) {
                return new ResponseEntity<>("Group or User not found", HttpStatus.NOT_FOUND);
            }

            List<Message> messages = messageRepository.findByGroupAndUser(group, user);
            if (messages.isEmpty()) {
                return new ResponseEntity<>("No messages found for the given group and user", HttpStatus.NOT_FOUND);
            }
            return ResponseEntity.ok().body(messages);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving messages: " + e.getMessage());
        }
    }
    
    @GetMapping("/status/{groupId}/{userId}")
    public ResponseEntity<?> getUserJoinStatus(@PathVariable Integer groupId, @PathVariable Integer userId) {
        try {
            Group group = groupRepos.findById(groupId).orElse(null);
            User user = userRepository.findById(userId).orElse(null);

            if (group == null || user == null) {
                return new ResponseEntity<>("Group or User not found", HttpStatus.NOT_FOUND);
            }

            List<Message> messages = messageRepository.findLatestMessageByGroupAndUser(group, user, PageRequest.of(0, 1));
            if (messages.isEmpty() || "leave".equals(messages.get(0).getType())) {
                return new ResponseEntity<>("User has not joined the group or has left", HttpStatus.NOT_FOUND);
            }

            return ResponseEntity.ok().body(messages.get(0));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error retrieving join status: " + e.getMessage());
        }
    }

    @GetMapping("/users/all")
    public ResponseEntity<List<Message>> getAllUsersByType(@RequestParam String type) {
        List<Message> messages = messageService.getAllUsersByType(type);
        return ResponseEntity.ok(messages);
    }


    
//    @GetMapping("/{groupId}/{userId}")
//    public ResponseEntity<?> getLatestMessageByGroupAndUser(@PathVariable Integer groupId, @PathVariable Integer userId) {
//        try {
//            Group group = groupRepos.findById(groupId).orElse(null);
//            User user = userRepository.findById(userId).orElse(null);
//
//            if (group == null || user == null) {
//                return new ResponseEntity<>("Group or User not found", HttpStatus.NOT_FOUND);
//            }
//
//            Pageable pageable = PageRequest.of(0, 1); // Get only the latest message
//            Optional<Message> message = messageRepository.findLatestMessageByGroupAndUser(group, user, pageable).stream().findFirst();
//            
//            if (message.isEmpty()) {
//                return new ResponseEntity<>("No messages found for the given group and user", HttpStatus.NOT_FOUND);
//            }
//            return ResponseEntity.ok().body(message.get());
//        } catch (Exception e) {
//            e.printStackTrace();
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Error retrieving messages: " + e.getMessage());
//        }
//    }
    
}
