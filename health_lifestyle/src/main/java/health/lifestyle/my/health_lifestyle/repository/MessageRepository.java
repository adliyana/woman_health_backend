package health.lifestyle.my.health_lifestyle.repository;


import java.awt.print.Pageable;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import health.lifestyle.my.health_lifestyle.model.Message;
import health.lifestyle.my.health_lifestyle.model.Group;
import health.lifestyle.my.health_lifestyle.model.User;

public interface MessageRepository extends JpaRepository<Message, Integer> {
    List<Message> findByGroupAndUserAndType(Group group, User user, String type);
    
    List<Message> findByGroupAndUser(Group group, User user);
    
    List<Message> findLatestMessageByGroupAndUser(Group group, User user, PageRequest pageRequest);
    
    List<Message> findByType(String type);

    
//    @Query("SELECT m FROM Message m WHERE m.group = :group AND m.user = :user ORDER BY m.dateTime DESC")
//    Optional<Message> findLatestMessageByGroupAndUser(@Param("group") Group group, @Param("user") User user, Pageable pageable);
//    
}
