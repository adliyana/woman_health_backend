package health.lifestyle.my.health_lifestyle.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import health.lifestyle.my.health_lifestyle.model.Period;
import health.lifestyle.my.health_lifestyle.model.User;

public interface PeriodRepository extends JpaRepository<Period, Integer> {
	
	@Query(value="SELECT * FROM period "
			+ " WHERE UserID = :userId ",
			nativeQuery = true)
	public Period findPeriodByUserId(@Param("userId")int userID);
	

}
