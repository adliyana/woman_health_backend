package health.lifestyle.my.health_lifestyle.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import health.lifestyle.my.health_lifestyle.model.Role;
import health.lifestyle.my.health_lifestyle.model.User;
import health.lifestyle.my.health_lifestyle.repository.RoleRepository;
import health.lifestyle.my.health_lifestyle.repository.UserRepository;

/**
 * This is the User Controller class
 * 
 * author Adib Adliyana
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserRepository userRepos;

    @Autowired
    private RoleRepository roleRepository;

    /**
     * Implementation of Listing all users module
     * @return
     */
    @GetMapping
    public List<User> getUsers(){
        return userRepos.findAll();
    }

    /**
     * Implementation for user login module
     * @param user
     * @return
     */
    @PostMapping("/login")
    public ResponseEntity<?> Userlogin (@RequestBody User user){
        User loginUser = userRepos.Login(user.getUsername(), user.getPassword());

        if(loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("This user does not exist or invalid credentials");
        }

        // Remove sensitive data before returning
        loginUser.setPassword(null);

        return ResponseEntity.ok().body(loginUser);
    }

    /**
     * Implementation for user registration module
     * @param user
     * @return
     */
    @PostMapping("/register")
    public ResponseEntity<?> Register(@RequestBody User user) {
        try {
            // Retrieve the role from the database based on roleId
            Role role = roleRepository.findById(user.getRole().getRoleId())
                    .orElseThrow(() -> new RuntimeException("Role not found"));

            // Set the role to the user
            user.setRole(role);

            // Save the user
            User savedUser = userRepos.save(user);

            // Remove sensitive data before returning
            savedUser.setPassword(null);

            return ResponseEntity.ok().body(savedUser);
        } catch (Exception e) {
            e.printStackTrace(); // Log the exception for debugging
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error registering user: " + e.getMessage());
        }
    }

    /**
     * Implementation for user update module
     * @param id
     * @param updatedUser
     * @return
     */
    @PutMapping("/update/{id}")
    public ResponseEntity<?> UpdateUser(@PathVariable Integer id, 
                                        @RequestBody User updatedUser) {
        try {
            User existingUser = userRepos.findByUserId(id);

            if (existingUser == null) {
                return new ResponseEntity<>("User not found", 
                        HttpStatus.NOT_FOUND);
            }

            // Update fields if provided
            if (updatedUser.getUsername() != null) {
                existingUser.setUsername(updatedUser.getUsername());
            }

            if (updatedUser.getEmail() != null) {
                existingUser.setEmail(updatedUser.getEmail());
            }

            if (updatedUser.getPassword() != null) {
                existingUser.setPassword(updatedUser.getPassword());
            }
            
            if (updatedUser.getBirthOfDate() != null) {
                existingUser.setBirthOfDate(updatedUser.getBirthOfDate());
            }
            
            userRepos.save(existingUser);
            
            return new ResponseEntity<>("User updated successfully", HttpStatus.OK);
         
        } catch (Exception e) {
            e.printStackTrace(); // Log the exception for debugging
            return new ResponseEntity<>("Error updating user", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Retrieve a certain admin user personal information based on userId
     * 
     * @param userId
     * @return
     */
    @GetMapping("/account/{userId}")
    public User getUserbyId(@PathVariable Integer userId) {
        return userRepos.findByUserId(userId);
    }

    @GetMapping("/email/{email}")
    public User getUserbyEmail(@PathVariable String email) {
        return userRepos.findUserByEmail(email);
    }

    /**
     * Implementation for user password reset module
     * @param userId
     * @param updatedUser
     * @return
     */
    @PutMapping("/resetpassword/{userId}")
    public ResponseEntity<?> ResetPassword(@PathVariable Integer userId, 
                                           @RequestBody User updatedUser) {
        try {
            User existingUser = userRepos.findByUserId(userId);

            if (existingUser == null) {
                return new ResponseEntity<>("User not found", 
                        HttpStatus.NOT_FOUND);
            }

            if (updatedUser.getPassword() != null) {
                existingUser.setPassword(updatedUser.getPassword());
            }
            userRepos.save(existingUser);
            
            return new ResponseEntity<>("Reset password successfully", HttpStatus.OK);
         
        } catch (Exception e) {
            e.printStackTrace(); // Log the exception for debugging
            return new ResponseEntity<>("Error resetting password", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
