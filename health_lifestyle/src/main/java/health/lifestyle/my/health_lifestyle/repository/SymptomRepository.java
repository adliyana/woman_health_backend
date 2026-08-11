package health.lifestyle.my.health_lifestyle.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import health.lifestyle.my.health_lifestyle.model.Symptom;

public interface SymptomRepository extends JpaRepository<Symptom, Integer> {
    List<Symptom> findByUserUserId(int userId);

    @Query("SELECT s FROM Symptom s JOIN FETCH s.period p WHERE p.modifiedDate = (SELECT MAX(p2.modifiedDate) FROM Period p2 WHERE p2.user.userId = :userId) AND s.user.userId = :userId")
    List<Symptom> findSymptomsWithLatestModifiedDate(@Param("userId") int userId);
    
    @Query(value = "SELECT * FROM symptom WHERE userID = :userId ORDER BY date DESC LIMIT 1", nativeQuery = true)
    Optional<Symptom> findLatestSymptomByUserId(@Param("userId") int userId);
    
    List<Symptom> findByUserUserId(Integer userId);
}

	
