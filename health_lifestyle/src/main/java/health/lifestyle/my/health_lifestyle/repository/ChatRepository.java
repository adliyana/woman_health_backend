package health.lifestyle.my.health_lifestyle.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import health.lifestyle.my.health_lifestyle.model.Chat;
import health.lifestyle.my.health_lifestyle.model.Group;

public interface ChatRepository extends JpaRepository<Chat, Integer>{

    List<Chat> findByMessage_Group_GroupId(int groupId);
    
    List<Chat> findByMessage_MessageId(int messageId);
    
    Optional<Chat> findById(int chatId);
    
    Optional<Chat> findByMessage_MessageIdAndDateTime(int messageId, LocalDateTime dateTime);

}
