package health.lifestyle.my.health_lifestyle.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import health.lifestyle.my.health_lifestyle.model.Group;

public interface GroupRepository extends JpaRepository<Group, Integer>{
	
	List<Group> findByUserUserId(Integer userId);
	
	 // Method to find a group by its name
    Optional<Group> findByName(String name);

}
