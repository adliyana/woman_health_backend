package health.lifestyle.my.health_lifestyle.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import health.lifestyle.my.health_lifestyle.model.Role;
import health.lifestyle.my.health_lifestyle.model.User;
import health.lifestyle.my.health_lifestyle.repository.RoleRepository;
import health.lifestyle.my.health_lifestyle.repository.UserRepository;

/**
 * This is the Role Controller class
 * 
 * @author Adib Adliyana
 */

@RestController
@RequestMapping("/role")
public class RoleController {

	@Autowired
	private RoleRepository roleRepos;
	
	/**
	 * Implementation of Listing all role module
	 * @return
	 */
	@GetMapping
	public List<Role> getRole(){
		return roleRepos.findAll();
	}

}
