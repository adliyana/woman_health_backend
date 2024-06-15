package health.lifestyle.my.health_lifestyle.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import health.lifestyle.my.health_lifestyle.model.Image;
import health.lifestyle.my.health_lifestyle.model.User;


@Service

public class ImageService {

	@Autowired
	 private health.lifestyle.my.health_lifestyle.repository.ImageRepository imageRepository;

	 public void save(MultipartFile file, int userId) throws IOException {
		 Image image = new Image();
	     image.setImageId(java.util.UUID.randomUUID().toString());
	     image.setName(StringUtils.cleanPath(file.getOriginalFilename()));
	     image.setType(file.getContentType());
	     image.setSize(file.getSize());
	     image.setData(file.getBytes());
	        
	     // Set the user ID by creating a User object with the provided ID
	     User user = new User();
	     user.setUserId(userId);
	     image.setUserId(user);

	     imageRepository.save(image);
	 }
	 
	 public Optional<Image> getUserProfileImage(int userId){
		 return imageRepository.findUserProfileImage(userId);
	 }
	 
	 public Optional<Image> getUserOctetProfileImage(int userid){
		 return imageRepository.findUserOctetProfileImage(userid);
	 }
	    
	 public Optional<Image> getFile(int id) {
	     return imageRepository.findById(id);
	 }
	    

	    public List<Image> getAllFiles() {
	        return imageRepository.findAll();
	    }
	    
	    public List<Image> getAllFilesList() {
	        return imageRepository.findAll();
	    }

	    public void deleteFile(int id) {
	    	imageRepository.deleteById(id);
	    } 

	    public void updateImage(MultipartFile file, int id) throws IOException {
	    	Image image = null;
	    	
	    	if(imageRepository.findUserOctetStreamProfileImage(id) != null) {
	    		image = imageRepository.findUserOctetStreamProfileImage(id);
	    	}
	    	else {
	    		image = imageRepository.findUserViewProfileImage(id);
	    	}
	        
	        System.out.println(id);
	        
	        image.setImageId(java.util.UUID.randomUUID().toString());
	        image.setName(StringUtils.cleanPath(file.getOriginalFilename()));
	        image.setType(file.getContentType());
	        image.setSize(file.getSize());
	        image.setData(file.getBytes());
	        
	        imageRepository.save(image);
	    }
	
}
