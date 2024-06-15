package health.lifestyle.my.health_lifestyle.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import health.lifestyle.my.health_lifestyle.model.Category;
import health.lifestyle.my.health_lifestyle.model.User;
import health.lifestyle.my.health_lifestyle.repository.CategoryRepository;
import health.lifestyle.my.health_lifestyle.repository.UserRepository;

/**
 * This is Category controller
 * 
 * @author Adib Adliyana
 */

@RestController
@RequestMapping("/category")
public class CategoryController {

	@Autowired
	private CategoryRepository categoryRepos;
	
	/**
	 * Implementation of Listing all category module
	 * @return
	 */
	@GetMapping
	public List<Category> getCategory(){
		return categoryRepos.findAll();
	}

}
