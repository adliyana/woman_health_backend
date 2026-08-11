package health.lifestyle.my.health_lifestyle.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="chat")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Chat {

	 	@Id
	    @GeneratedValue(strategy=GenerationType.IDENTITY)
	    @Column(name = "chatID")
	    private int chatId;
	    
	    @Column(name = "context")
	    private String context;
	    
	    @Column(name = "dateTime")
	    private LocalDateTime dateTime;
	    
	    @ManyToOne
	    @JoinColumn(name = "messageID")
	    private Message message;

		public int getChatId() {
			return chatId;
		}

		public void setChatId(int chatId) {
			this.chatId = chatId;
		}

		public String getContext() {
			return context;
		}

		public void setContext(String context) {
			this.context = context;
		}

		public LocalDateTime getDateTime() {
			return dateTime;
		}

		public void setDateTime(LocalDateTime dateTime) {
			this.dateTime = dateTime;
		}

		public Message getMessage() {
			return message;
		}

		public void setMessage(Message message) {
			this.message = message;
		}

}
