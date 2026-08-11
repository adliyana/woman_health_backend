package health.lifestyle.my.health_lifestyle.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import health.lifestyle.my.health_lifestyle.model.Period;
import health.lifestyle.my.health_lifestyle.model.Symptom;
import health.lifestyle.my.health_lifestyle.repository.PeriodRepository;
import health.lifestyle.my.health_lifestyle.repository.SymptomRepository;

/**
 * This is the Symptom Controller class
 * 
 * Handles requests related to symptoms.
 * 
 */
@RestController
@RequestMapping("/symptom")
public class SymptomController {

    private static final Logger logger = LoggerFactory.getLogger(SymptomController.class);

    @Autowired
    private SymptomRepository symptomRepository;

    @Autowired
    private PeriodRepository periodRepository;
    
    /**
     * Get all symptoms for a specific user.
     *
     * @param userId The ID of the user.
     * @return List of symptoms for the user.
     */
    @GetMapping("/{userId}")
    public List<Symptom> getSymptomsByUserId(@PathVariable Integer userId) {
        return symptomRepository.findByUserUserId(userId);
    }

    /**
     * Get the latest symptom for a specific user.
     *
     * @param userId The ID of the user.
     * @return The latest symptom for the user.
     */
    @GetMapping("/latest/{userId}")
    public ResponseEntity<Symptom> getLatestSymptomByUserId(@PathVariable Integer userId) {
        Optional<Symptom> latestSymptomOpt = symptomRepository.findLatestSymptomByUserId(userId);

        if (latestSymptomOpt.isPresent()) {
            return ResponseEntity.ok(latestSymptomOpt.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    /**
     * Save a new symptom.
     *
     * @param symptom The symptom to save.
     * @return The saved symptom.
     */
    @PostMapping("/save/{userId}")
    public ResponseEntity<String> saveSymptom(@PathVariable Integer userId, @RequestBody Symptom symptom) {
        try {
            // Fetch the previous period before the current one being inserted
            Optional<Period> previousPeriodOpt = periodRepository.findPreviousPeriod(userId, symptom.getPeriod().getStartDate());

            if (previousPeriodOpt.isEmpty()) {
                // If there's no previous period, set the symptom description to indicate it's the first entry
                symptom.setSymptom("No previous period data available. This is the first period entry.");
            } else {
                Period previousPeriod = previousPeriodOpt.get();
                Period currentPeriod = symptom.getPeriod();

                // If the previous period's essential data is null, skip the comparison logic
                if (previousPeriod.getEndDate() == null || previousPeriod.getPredictionDate() == null || currentPeriod.getStartDate() == null) {
                    symptom.setSymptom("Symptom recorded. Insufficient previous data for comparison.");
                } else {
                    LocalDate previousPeriodEndDate = previousPeriod.getEndDate();
                    LocalDate currentPeriodStartDate = currentPeriod.getStartDate();
                    String symptomDescription;

                    long daysAfterEndDate = ChronoUnit.DAYS.between(previousPeriodEndDate, currentPeriodStartDate);

                    // Check for Istihadah
                    if (daysAfterEndDate > 0 && daysAfterEndDate <= 15) {
                        symptomDescription = "Istihadah detected: The current period starts within 15 days after the end of the previous period (on day " 
                                             + daysAfterEndDate + "). As a Muslim, you are obligated to recognize this as irregular bleeding according to Islamic rulings and follow the appropriate religious guidelines.";
                    } else {
                        // Proceed with normal period comparison logic
                        LocalDate predictedStartDate = previousPeriod.getPredictionDate();
                        long daysDifference = ChronoUnit.DAYS.between(predictedStartDate, currentPeriodStartDate);

                        if (daysDifference > 0) {
                            symptomDescription = "Period is late by " + daysDifference + " days compared to the previous prediction. Possible causes include hormonal imbalance, significant weight changes or underlying medical conditions such as polycystic ovary syndrome (PCOS) or thyroid disorders. It is advisable to consult a healthcare provider for a thorough evaluation.";
                        } else if (daysDifference < 0) {
                            symptomDescription = "Period is early by " + Math.abs(daysDifference) + " days compared to the previous prediction. Causes of early periods may include hormonal fluctuations, significant changes in lifestyle or weight, or conditions such as endometriosis or uterine fibroids. Consultation with a healthcare provider is recommended to rule out any potential issues.";
                        } else {
                            symptomDescription = "Period is on time compared to the previous prediction.";
                        }
                    }
                    symptom.setSymptom(symptomDescription);
                }
            }

            symptom.setDate(LocalDateTime.now());

            Symptom savedSymptom = symptomRepository.save(symptom);
            return ResponseEntity.ok("Symptom saved successfully.");
        } catch (Exception e) {
            logger.error("Error saving symptom for user with userId {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while saving the symptom data.");
        }
    }

    /**
     * Save a symptom based on the latest period's modified date for a user.
     *
     * @param userId The ID of the user.
     * @param symptom The symptom to save.
     * @return The saved symptom.
     */
    @PostMapping("/compare/{userId}")
    public ResponseEntity<Symptom> saveSymptomBasedOnPeriodComparison(@PathVariable Integer userId, @RequestBody Symptom symptom) {
        List<Period> periods = periodRepository.findLatestTwoPeriodsByUserId(userId);

        if (periods.size() < 2) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }

        Period latestPeriod = periods.get(0);
        Period previousPeriod = periods.get(1);

        boolean lengthChanged = false;
        String symptomDescription = "";

        if (latestPeriod.getPeriodLength() != previousPeriod.getPeriodLength()) {
            lengthChanged = true;
            if (latestPeriod.getPeriodLength() > previousPeriod.getPeriodLength()) {
                symptomDescription = "Your period is longer than usual. This could be due to several factors, including hormonal imbalances, underlying health conditions or other physiological changes.";
            } else {
                symptomDescription = "Your period is shorter than usual. This may be due to factors such as recent lifestyle changes, variations in diet or exercise, hormonal shifts or other natural body adjustments.";
            }
        } else if (latestPeriod.getCycleLength() != previousPeriod.getCycleLength()) {
            lengthChanged = true;
            if (latestPeriod.getCycleLength() > previousPeriod.getCycleLength()) {
                symptomDescription = "Your cycle length is longer than usual. Possible causes could include hormonal imbalances, changes in health or natural body variations.";
            } else {
                symptomDescription = "Your cycle length is shorter than usual. This may be due to factors such as recent lifestyle changes, diet or other normal physiological adjustments.";
            }
        }

        if (!lengthChanged) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }

        symptom.setSymptom(symptomDescription);
        symptom.setPeriod(latestPeriod);
        Symptom savedSymptom = symptomRepository.save(symptom);
        return ResponseEntity.ok(savedSymptom);
    }
    
    @GetMapping("/dates/{userId}")
    public ResponseEntity<Map<LocalDate, List<Symptom>>> getSymptomDatesByUserId(@PathVariable Integer userId) {
        try {
            // Fetch all symptoms for the user
            List<Symptom> symptoms = symptomRepository.findByUserUserId(userId);

            // Group symptoms by date
            Map<LocalDate, List<Symptom>> symptomDates = symptoms.stream()
                    .collect(Collectors.groupingBy(symptom -> symptom.getDate().toLocalDate()));

            if (symptomDates.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }

            return ResponseEntity.ok(symptomDates);
        } catch (Exception e) {
            logger.error("Error fetching symptom dates for user with userId {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }
}
