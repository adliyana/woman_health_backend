package health.lifestyle.my.health_lifestyle.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import health.lifestyle.my.health_lifestyle.model.Tip;
import health.lifestyle.my.health_lifestyle.repository.TipRepository;
import jakarta.servlet.annotation.MultipartConfig;

@RestController
@MultipartConfig
@RequestMapping("/tip")
public class TipController {
	
	@Autowired
	private TipRepository tipRepos;
	
	/**
	 * Implementation of Listing all users module
	 * @return
	 */
	@GetMapping
	public List<Tip> getTips(){
		return tipRepos.findAll();
	}
}
