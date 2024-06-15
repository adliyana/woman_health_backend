package health.lifestyle.my.health_lifestyle.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import health.lifestyle.my.health_lifestyle.model.Group;

public interface GroupRepository extends JpaRepository<Group, Integer>{
	
	List<Group> findByUserUserId(Integer userId);

}
