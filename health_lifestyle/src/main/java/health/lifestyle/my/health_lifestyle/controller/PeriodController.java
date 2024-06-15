package health.lifestyle.my.health_lifestyle.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import health.lifestyle.my.health_lifestyle.model.Period;
import health.lifestyle.my.health_lifestyle.model.User;
import health.lifestyle.my.health_lifestyle.repository.PeriodRepository;

/**
 * This is the Cycle Controller class
 * 
 * @author Adib Adliyana
 */

@RestController
@RequestMapping("/period")
public class PeriodController {

	@Autowired
	private PeriodRepository periodRepos;
	
	/**
	 * 
	 * @return
	 */
	@GetMapping
	public List<Period> getPeriod(){
		return periodRepos.findAll();
	}
	
	/**
	 * 
	 * @param cycle
	 * @return
	 */
	@PostMapping("/tracker")
	public Period periodTracker(@RequestBody Period period) {
		return periodRepos.save(period);
	}
	
	
	
	@GetMapping("/view/{userId}")
	public Period getPeriodbyUserId(@PathVariable Integer userId) {
		return periodRepos.findPeriodByUserId(userId);
	}
	
	@PutMapping("/update/{periodId}")
	public Period updatePeriod(@PathVariable Integer periodId, @RequestBody Period periodDetails) {
	    Optional<Period> optionalPeriod = periodRepos.findById(periodId);

	    if (optionalPeriod.isPresent()) {
	        Period existingPeriod = optionalPeriod.get();
	        existingPeriod.setCycleLength(periodDetails.getCycleLength());
	        existingPeriod.setPeriodLength(periodDetails.getPeriodLength());
	        existingPeriod.setStartDate(periodDetails.getStartDate());
	        existingPeriod.setEndDate(periodDetails.getEndDate());
	        existingPeriod.setOvulationDate(periodDetails.getOvulationDate());
	        return periodRepos.save(existingPeriod);
	    } else {
	        throw new RuntimeException("Period not found with id " + periodId);
	    }
	}

}
