package health.lifestyle.my.health_lifestyle.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import health.lifestyle.my.health_lifestyle.model.User;

public interface UserRepository extends JpaRepository<User, Integer> {
    
    /**
     * User Login
     * 
     * @param username
     * @param password
     * @return User
     */
    @Query(value="SELECT * FROM user WHERE username = :username AND password = :password", 
            nativeQuery = true)
    User Login(@Param("username") String username, 
               @Param("password") String password);

    /**
     * Retrieve a user by User ID
     * 
     * @param userId
     * @return User
     */
    @Query(value="SELECT * FROM user WHERE userID = :userId", nativeQuery = true)
    User findByUserId(@Param("userId") int userId);

    /**
     * Retrieve a user by email
     * 
     * @param email
     * @return User
     */
    @Query(value="SELECT * FROM user WHERE email = :email", nativeQuery = true)
    User findUserByEmail(@Param("email") String email);
}
