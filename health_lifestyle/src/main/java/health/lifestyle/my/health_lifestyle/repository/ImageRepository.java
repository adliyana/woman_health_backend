package health.lifestyle.my.health_lifestyle.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import health.lifestyle.my.health_lifestyle.model.Image;


public interface ImageRepository extends JpaRepository<Image, Integer>{

	
	/**
	 * Handling get image where type = "application/octet-stream"
	 * @param userId
	 * @return
	 */
	@Query(value="SELECT * FROM image "
			+ " WHERE UserID = :UserID"
			+ " AND type LIKE 'application/octet-stream%'", 
			nativeQuery = true)
	public Optional<Image> findUserOctetProfileImage(@Param("UserID")int userId);
	
	/**
	 * Handling get image where type = "image/(jpeg,png...)"
	 * @param userId
	 * @return
	 */
	@Query(value="SELECT * FROM image "
			+ " WHERE UserID = :UserID"
			+ " AND type LIKE 'image%'", 
			nativeQuery = true)
	public Optional<Image> findUserProfileImage(@Param("UserID")int userId);

	
	@Query(value="SELECT * FROM image "
			+ " WHERE UserID = :UserID"
			+ " AND type LIKE 'application/octet-stream%'", 
			nativeQuery = true)
	public Image findUserOctetStreamProfileImage(@Param("UserID")int userId);
	
	
	@Query(value="SELECT * FROM image "
			+ " WHERE UserID = :UserID"
			+ " AND type LIKE 'image%'", 
			nativeQuery = true)
	public Image findUserViewProfileImage(@Param("UserID")int userId);

}
