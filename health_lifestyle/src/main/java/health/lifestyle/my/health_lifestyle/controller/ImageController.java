package health.lifestyle.my.health_lifestyle.controller;

import java.util.Optional;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import health.lifestyle.my.health_lifestyle.model.Image;
import health.lifestyle.my.health_lifestyle.service.ImageService;
import jakarta.servlet.annotation.MultipartConfig;

@RestController
@MultipartConfig
@RequestMapping("/image")
public class ImageController {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(ImageController.class);

    @Autowired
    private ImageService imageService;
	
    @PostMapping("/uploadSingleImage/{userId}")
    public ResponseEntity<String> uploadImage(@RequestParam("image") MultipartFile image,
    		@PathVariable("userId") int user) {
        try { 
        	/**
        	 * LOGGER: used to display string in Console tab
        	 */
            LOGGER.info("---------------------------------");
        	LOGGER.info("    Uploading file to server...  ");
        	LOGGER.info("---------------------------------");
        	imageService.save(image, user);

            LOGGER.info("Image uploaded.");

            return ResponseEntity.status(HttpStatus.OK)
                    .body(String.format("Image uploaded successfully: %s", image.getOriginalFilename()));
        } catch (Exception e) {
            LOGGER.error("Could not upload the file: {}!", image.getOriginalFilename());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(String.format("Could not upload the image: %s!", image.getOriginalFilename()));
        }
    }
	
	/**
     * This method update user profile image based on user id
     * @param file
     * @param id
     * @return
     */
     @PutMapping("/updateImage/{id}")
     public ResponseEntity<String> updateImage(@RequestParam("image") MultipartFile file, @PathVariable("id") int id) {
     	System.out.println("Updating user: " + id + " profile image");
        try {
            LOGGER.info("Updating the image {}", file.getOriginalFilename());

            Optional<Image> fileEntityOptional = imageService.getUserOctetProfileImage(id);
            Optional<Image> fileOptional = imageService.getUserProfileImage(id);
            if (!fileEntityOptional.isPresent() && !fileOptional.isPresent()) {
                LOGGER.info("Image is not found for user: {}", id);
                return ResponseEntity.notFound().build();
            }
            
            imageService.updateImage(file, id);
            LOGGER.info("Image is updated: {}", file.getOriginalFilename());
            return ResponseEntity.ok(String.format("Image updated successfully: %s", file.getOriginalFilename()));
            
        } catch (Exception e) { 
            LOGGER.error("Could not update the image: {}!", file.getOriginalFilename(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(String.format("Could not update the image: %s due to %s", file.getOriginalFilename(), e.getMessage()));
        }
     }
     
     /**
      * View user profile
      * @param id
      * @return
      */
     @GetMapping("/getProfileImage/{id}")
     public ResponseEntity<byte[]> getUserImage(@PathVariable int id) {

         LOGGER.info("Loading the image: {}", id);

        
         Optional<Image> imageEntityOptional = imageService.getUserProfileImage(id);
         Optional<Image> imageOptional = imageService.getUserOctetProfileImage(id);
         
         if (imageEntityOptional.isPresent()) {
        	 Image fileEntity = imageEntityOptional.get();
             return ResponseEntity.ok()
                     .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileEntity.getName() + "\"")
                     .contentType(MediaType.valueOf(fileEntity.getType()))
                     .body(fileEntity.getData());
         }
         else if (imageOptional.isPresent()) {
        	 Image fileEntity = imageOptional.get();
             return ResponseEntity.ok()
                     .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileEntity.getName() + "\"")
                     .contentType(MediaType.valueOf(fileEntity.getType()))
                     .body(fileEntity.getData());
         }
         else {
        	 LOGGER.info("Image is not found: {}", id);
             return ResponseEntity.notFound()
                     .build();
         }

     }
     
   
}
