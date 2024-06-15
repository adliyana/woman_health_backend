package health.lifestyle.my.health_lifestyle.model;

import org.hibernate.annotations.GenericGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="image")
public class Image {
	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column (name = "imageNum")
	private int imageNum;
	
	//@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid2")
	@Column (name = "imageId")
    private String imageId;
	
	@Column (name = "name")
    private String name;

	@Column (name = "type")
    private String type;

	@Column (name = "size")
    private Long size;

    @Lob
    @Column (name = "data")
    private byte[] data;
    
    @ManyToOne
	@JoinColumn(name = "userId")
	private User userId;

	public int getImageNum() {
		return imageNum;
	}

	public String getImageId() {
		return imageId;
	}

	public String getName() {
		return name;
	}

	public String getType() {
		return type;
	}

	public Long getSize() {
		return size;
	}

	public byte[] getData() {
		return data;
	}

	public User getUserId() {
		return userId;
	}

	public void setImageNum(int imageNum) {
		this.imageNum = imageNum;
	}

	public void setImageId(String imageId) {
		this.imageId = imageId;
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setType(String type) {
		this.type = type;
	}

	public void setSize(Long size) {
		this.size = size;
	}

	public void setData(byte[] data) {
		this.data = data;
	}

	public void setUserId(User userId) {
		this.userId = userId;
	}
}
