package health.lifestyle.my.health_lifestyle.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * This is Category class
 */
@Entity
@Table(name="category")
public class Category {

	/**
	 * The primary key for Category class
	 */
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column (name = "categoryID")
	private int categoryId;
	
	@Column (name = "name")
	private String name;

	
	/**
	 * Getters and Setters
	 */
	public int getCategoryId() {
		return categoryId;
	}

	public void setCategoryId(int categoryId) {
		this.categoryId = categoryId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
}
