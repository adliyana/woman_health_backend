package health.lifestyle.my.health_lifestyle.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * This is Role class
 * 
 * @author Adib Adliyana
 */
@Entity
@Table(name="role")
public class Role {

	/**
	 * The primary key for User class
	 */
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column (name = "roleID")
	private int roleId;
	
	@Column (name = "name")
	private String name;

	public int getRoleId() {
		return roleId;
	}

	public void setRoleId(int roleId) {
		this.roleId = roleId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

}
