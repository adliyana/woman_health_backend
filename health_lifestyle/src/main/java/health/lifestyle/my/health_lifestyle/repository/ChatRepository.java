package health.lifestyle.my.health_lifestyle.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import health.lifestyle.my.health_lifestyle.model.Chat;
import health.lifestyle.my.health_lifestyle.model.Group;

public interface ChatRepository extends JpaRepository<Chat, Integer>{

    List<Chat> findByMessage_Group_GroupId(int groupId);
}
