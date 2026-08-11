package health.lifestyle.my.health_lifestyle.model;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * This is User class
 * 
 * @author Adib Adliyana
 */

@Entity
@Table(name="user")
public class User {
	
	
	/**
	 * The primary key for User class
	 */
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column (name = "userID")
	private int userId;
	
	@Column (name = "username")
	private String username;
	
	@Column (name = "email")
	private String email;
	
	// Write only will prevent user password from being returned in request
	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	@Column (name = "password")
	private String password;
	
	@Column (name = "birthOfDate")
	@JsonFormat(pattern = "yyyy-MM-dd")
	private LocalDate birthOfDate;
	
	@ManyToOne
	@JoinColumn (name = "roleID")
	private Role role;
	
	/**
	 * Getters and setters
	 */
	
	public int getUserId() {
		return userId;
	}
	public void setUserId(int userId) {
		this.userId = userId;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public LocalDate getBirthOfDate() {
        return birthOfDate;
    }
    public void setBirthOfDate(LocalDate birthOfDate) {
        this.birthOfDate = birthOfDate;
    }
	public Role getRole() {
		return role;
	}
	public void setRole(Role role) {
		this.role = role;
	}
}
