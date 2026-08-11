package health.lifestyle.my.health_lifestyle.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import health.lifestyle.my.health_lifestyle.model.Period;
import health.lifestyle.my.health_lifestyle.model.User;

public interface PeriodRepository extends JpaRepository<Period, Integer> {
	
	@Query(value="SELECT * FROM period WHERE UserID = :userId", nativeQuery = true)
	public List<Period> findPeriodsByUserId(@Param("userId") int userID);
	
	@Query(value = "SELECT p.* FROM period p " +
		    "INNER JOIN (" +
		    "    SELECT IFNULL(EXTRACT(YEAR_MONTH FROM startDate), EXTRACT(YEAR_MONTH FROM modifiedDate)) AS period_month, " +
		    "    MAX(modifiedDate) AS latest_modified " +
		    "    FROM period " +
		    "    WHERE userID = :userId " +
		    "    GROUP BY IFNULL(EXTRACT(YEAR_MONTH FROM startDate), EXTRACT(YEAR_MONTH FROM modifiedDate)) " +
		    ") pm ON IFNULL(EXTRACT(YEAR_MONTH FROM p.startDate), EXTRACT(YEAR_MONTH FROM p.modifiedDate)) = pm.period_month " +
		    "AND p.modifiedDate = pm.latest_modified " +
		    "WHERE p.userID = :userId " +
		    "ORDER BY p.modifiedDate DESC", nativeQuery = true)
		List<Period> findLatestPeriodsByUserId(@Param("userId") int userId);



	@Query(value = "SELECT * FROM period WHERE userID = :userId ORDER BY modifiedDate DESC LIMIT 2", nativeQuery = true)
    List<Period> findLatestTwoPeriodsByUserId(@Param("userId") int userId);
	
	@Query(value = "SELECT * FROM period WHERE userID = :userId AND startDate < :currentMonthStart ORDER BY startDate DESC LIMIT 1", nativeQuery = true)
    Optional<Period> findLatestPeriodBeforeMonth(@Param("userId") int userId, @Param("currentMonthStart") LocalDate currentMonthStart);

	@Query(value = "SELECT * FROM period WHERE userID = :userId ORDER BY startDate DESC LIMIT 1", nativeQuery = true)
    Optional<Period> findLatestPeriodByUserId(@Param("userId") int userId);
	
	@Query(value = "SELECT * FROM period WHERE userID = :userId AND startDate < :currentStartDate ORDER BY startDate DESC LIMIT 1", nativeQuery = true)
	Optional<Period> findPreviousPeriod(@Param("userId") int userId, @Param("currentStartDate") LocalDate currentStartDate);

	@Query(value = "SELECT * FROM period WHERE userID = :userId AND (startDate IS NOT NULL OR startDate IS NULL) ORDER BY startDate ASC", nativeQuery = true)
	List<Period> findAllPeriodsByUserIdWithDifferentStartDates(@Param("userId") int userId);

	/*
	 * Display all the start date of period by month
	 */
	@Query(value="SELECT * FROM period WHERE userID = :userId ORDER BY startDate ASC", nativeQuery = true)
	List<Period> findPeriodsPatternByUserId(@Param("userId") int userId);
	
	/*
	 * Display the cycle length and period length based on the start date NOT NULL
	 */
	@Query(value = "SELECT * FROM period WHERE userID = :userId AND startDate IS NOT NULL " +
            "ORDER BY startDate DESC", nativeQuery = true)
List<Period> findPeriodsLengthByUserId(@Param("userId") int userId);
	
	@Query(value = "SELECT * FROM period WHERE startDate IS NOT NULL AND predictionDate IS NOT NULL", nativeQuery = true)
	List<Period> findAllPeriodsWithValidDates();

}
