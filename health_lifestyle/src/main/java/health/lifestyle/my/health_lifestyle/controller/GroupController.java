package health.lifestyle.my.health_lifestyle.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import health.lifestyle.my.health_lifestyle.model.Group;
import health.lifestyle.my.health_lifestyle.model.User;
import health.lifestyle.my.health_lifestyle.repository.GroupRepository;
import health.lifestyle.my.health_lifestyle.repository.UserRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * This is the Group Controller class
 * 
 * author Adib Adliyana
 */

@RestController
@RequestMapping("/group")
public class GroupController {

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Implementation for creating a new group
     * @param requestData
     * @return
     */
    @PostMapping("/create")
    public ResponseEntity<?> CreateGroup(@RequestBody Map<String, Object> requestData) {
        try {
            String groupName = (String) requestData.get("name");
            Integer userId = (Integer) requestData.get("userId");

            // Fetch the user from the database
            User user = userRepository.findByUserId(userId);
            if (user == null) {
                return new ResponseEntity<>("User not found", HttpStatus.NOT_FOUND);
            }

            // Create and set the group
            Group group = new Group();
            group.setName(groupName);
            group.setUser(user);

            // Save the group
            Group savedGroup = groupRepository.save(group);

            // Return the saved group data
            return ResponseEntity.ok().body(savedGroup);
        } catch (Exception e) {
            e.printStackTrace(); // Log the exception for debugging
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating group: " + e.getMessage());
        }
    }
    
    /**
     * Implementation for listing all groups
     * @return
     */
    @GetMapping("/list")
    public ResponseEntity<List<Group>> listGroups() {
        try {
            List<Group> groups = groupRepository.findAll();
            return ResponseEntity.ok().body(groups);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }
    
    /**
     * Implementation for retrieving groups by userId
     * @param userId
     * @return
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getGroupsByUserId(@PathVariable Integer userId) {
        try {
            List<Group> groups = groupRepository.findByUserUserId(userId);
            if (groups.isEmpty()) {
                return new ResponseEntity<>("No groups found for the user", HttpStatus.NOT_FOUND);
            }
            return ResponseEntity.ok().body(groups);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving groups: " + e.getMessage());
        }
    }
    
    /**
     * Implementation for retrieving a group by groupId
     * @param groupId
     * @return
     */
    @GetMapping("/{groupId}")
    public ResponseEntity<?> getGroupById(@PathVariable Integer groupId) {
        try {
            Optional<Group> group = groupRepository.findById(groupId);
            if (group.isPresent()) {
                return ResponseEntity.ok().body(group.get());
            } else {
                return new ResponseEntity<>("Group not found", HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving group: " + e.getMessage());
        }
    }
    
    @DeleteMapping("/{groupId}")
    public ResponseEntity<?> deleteGroupById(@PathVariable Integer groupId) {
        try {
            Optional<Group> group = groupRepository.findById(groupId);
            if (group.isPresent()) {
                groupRepository.delete(group.get());
                return ResponseEntity.ok().body("Group with ID " + groupId + " deleted successfully");
            } else {
                return new ResponseEntity<>("Group not found", HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting group: " + e.getMessage());
        }
    }
    
    /**
     * Check if a group name already exists
     * @param requestData
     * @return
     */
    @PostMapping("/check")
    public ResponseEntity<?> checkGroupName(@RequestBody Map<String, Object> requestData) {
        try {
            String groupName = (String) requestData.get("name");
            Optional<Group> existingGroup = groupRepository.findByName(groupName);

            if (existingGroup.isPresent()) {
                return new ResponseEntity<>(Map.of("exists", true), HttpStatus.OK);
            } else {
                return new ResponseEntity<>(Map.of("exists", false), HttpStatus.OK);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error checking group name: " + e.getMessage());
        }
    }
}
