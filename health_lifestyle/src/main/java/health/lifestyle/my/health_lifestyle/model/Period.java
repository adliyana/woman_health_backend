package health.lifestyle.my.health_lifestyle.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * This is Cycle class
 * 
 * @author Adib Adliyana
 */

@Entity
@Table(name="period")
public class Period {

	/**
	 * The primary key for Cycle class
	 */
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column (name = "periodID")
	private int periodId;
	
	@Column (name = "periodLength")
	private int periodLength;
	
	@Column (name = "cycleLength")
	private int cycleLength;
	
	@Column (name = "startDate")
	private LocalDate startDate;
	
	@Column (name = "endDate")
	private LocalDate endDate;
	
	@Column (name = "ovulationDate")
	private LocalDate ovulationDate;
	
	@ManyToOne
	@JoinColumn (name = "userID")
	private User user;

	/**
	 * Getters and Setters
	 */
	public int getPeriodId() {
		return periodId;
	}

	public void setPeriodId(int periodId) {
		this.periodId = periodId;
	}

	public int getPeriodLength() {
		return periodLength;
	}

	public void setPeriodLength(int periodLength) {
		this.periodLength = periodLength;
	}

	public int getCycleLength() {
		return cycleLength;
	}

	public void setCycleLength(int cycleLength) {
		this.cycleLength = cycleLength;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	public LocalDate getOvulationDate() {
		return ovulationDate;
	}

	public void setOvulationDate(LocalDate ovulationDate) {
		this.ovulationDate = ovulationDate;
	}
	
	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

}
