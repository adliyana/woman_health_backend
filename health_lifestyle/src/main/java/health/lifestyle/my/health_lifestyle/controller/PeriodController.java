package health.lifestyle.my.health_lifestyle.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import health.lifestyle.my.health_lifestyle.model.Period;
import health.lifestyle.my.health_lifestyle.model.Symptom;
import health.lifestyle.my.health_lifestyle.model.User;
import health.lifestyle.my.health_lifestyle.repository.PeriodRepository;
import health.lifestyle.my.health_lifestyle.repository.SymptomRepository;
import health.lifestyle.my.health_lifestyle.repository.UserRepository;

/**
 * This is the Period Controller class
 */
@RestController
@RequestMapping("/period")
public class PeriodController {

    private static final Logger logger = LoggerFactory.getLogger(PeriodController.class);

    @Autowired
    private PeriodRepository periodRepos;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private SymptomRepository symptomRepository;
    
    @Autowired
    private SymptomController symptomController;
    
    /**
     * Get all periods
     * 
     * @return List of Periods
     */
    @GetMapping
    public List<Period> getPeriod(){
        return periodRepos.findAll();
    }
    
    /**
     * Track a period based on a specific start date and user ID.
     * 
     * @param userId The ID of the user.
     * @param periodDetails Object containing the start date.
     * @return The calculated and saved Period object.
     */
    @PostMapping("/tracker/{userId}")
    public ResponseEntity<?> periodTracker(@PathVariable Integer userId, @RequestBody Period periodRequest) {
        try {
            // Retrieve the User from the database using the userID from the path variable
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid user ID: " + userId));

            // Retrieve the most recent Period object for the user
            Optional<Period> latestPeriodOpt = periodRepos.findLatestPeriodsByUserId(userId).stream().findFirst();

            // Determine periodLength and cycleLength based on latest period or defaults
            int periodLength = periodRequest.getPeriodLength();
            if (periodLength <= 0) {
                periodLength = latestPeriodOpt.map(Period::getPeriodLength).orElse(5); // Default to 5 days if not provided
            }

            int cycleLength = periodRequest.getCycleLength();
            if (cycleLength <= 0) {
                cycleLength = latestPeriodOpt.map(Period::getCycleLength).orElse(28); // Default to 28 days if not provided
            }

            // Determine startDate from request
            LocalDate startDate = periodRequest.getStartDate();
            if (startDate == null) {
                startDate = LocalDate.now(); // Default to current date if not provided
            }

            // Calculate other dates based on startDate, periodLength, and cycleLength
            LocalDate endDate = startDate.plusDays(periodLength - 1);
            LocalDate ovulationDate = startDate.plusDays(cycleLength - 14);
            LocalDate predictionDate = startDate.plusDays(cycleLength);

            // Create new Period object
            Period newPeriod = new Period();
            newPeriod.setUser(user);
            newPeriod.setPeriodLength(periodLength);
            newPeriod.setCycleLength(cycleLength);
            newPeriod.setStartDate(startDate);
            newPeriod.setEndDate(endDate);
            newPeriod.setOvulationDate(ovulationDate);
            newPeriod.setPredictionDate(predictionDate);
            newPeriod.setModifiedDate(LocalDateTime.now());

            // Save the new Period to the database
            Period savedPeriod = periodRepos.save(newPeriod);

            // Create a new symptom based on the saved period
            Symptom symptom = new Symptom();
            symptom.setUser(user); // Link symptom to the user
            symptom.setPeriod(savedPeriod); // Link symptom to the saved period

            // Call the method to create and save the symptom with comparison logic
            ResponseEntity<String> symptomResponse = symptomController.saveSymptom(userId, symptom);
            if (symptomResponse.getStatusCode() != HttpStatus.OK) {
                throw new RuntimeException("Failed to save symptom: " + symptomResponse.getBody());
            }

            // Return the saved period and the result of the symptom saving
            return ResponseEntity.status(HttpStatus.CREATED).body(savedPeriod);
        } catch (IllegalArgumentException e) {
            logger.error("Validation error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error saving period for user with userId {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while saving the period data.");
        }
    }
    
    /**
     * Get periods by user ID
     * 
     * @param userId
     * @return List of Periods
     */
    @GetMapping("/view/{userId}")
    public List<Period> getPeriodsByUserId(@PathVariable Integer userId) {
        return periodRepos.findPeriodsByUserId(userId);
    }
    
    /**
     * Update a period
     * 
     * @param periodId
     * @param periodDetails
     * @return updated Period
     */
    @PostMapping("/update/{periodId}")
    public ResponseEntity<Period> updatePeriod(@PathVariable Integer periodId, @RequestBody Period periodDetails) {
        // Create a new Period record
        Optional<Period> existingPeriodOpt = periodRepos.findById(periodId);

        if (!existingPeriodOpt.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        Period existingPeriod = existingPeriodOpt.get();

        Period newPeriod = new Period();
        newPeriod.setPeriodLength(periodDetails.getPeriodLength());
        newPeriod.setCycleLength(periodDetails.getCycleLength());
        newPeriod.setStartDate(existingPeriod.getStartDate()); // Keep the original start date
        newPeriod.setEndDate(existingPeriod.getStartDate().plusDays(periodDetails.getPeriodLength() - 1));
        newPeriod.setOvulationDate(existingPeriod.getStartDate().plusDays(periodDetails.getCycleLength() - 14));
        newPeriod.setPredictionDate(existingPeriod.getStartDate().plusDays(periodDetails.getCycleLength()));
        newPeriod.setModifiedDate(LocalDateTime.now());
        newPeriod.setUser(periodDetails.getUser());

        // Save the new period record
        Period savedPeriod = periodRepos.save(newPeriod);
        return ResponseEntity.status(HttpStatus.OK).body(savedPeriod);
    }

    /**
     * Get the latest period for a specific user.
     *
     * @param userId The ID of the user.
     * @return The latest period for the user.
     */
//    @GetMapping("/latest/{userId}")
//    public ResponseEntity<List<Period>> getLatestPeriodsByUserId(@PathVariable Integer userId) {
//        try {
//            List<Period> periods = periodRepos.findLatestPeriodsByUserId(userId);
//            
//            // If no periods are found, return a 204 No Content status
//            if (periods.isEmpty()) {
//                return ResponseEntity.noContent().build();
//            }
//
//            return ResponseEntity.ok(periods);
//        } catch (Exception e) {
//            logger.error("Error fetching latest periods for userId: " + userId, e);
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
//        }
//    }

    /*
     * Display for calendar
     */
    @GetMapping("/latest/{userId}")
    public ResponseEntity<List<Period>> getAllPeriodsByUserId(@PathVariable Integer userId) {
        try {
            List<Period> periods = periodRepos.findAllPeriodsByUserIdWithDifferentStartDates(userId);
            
            // If no periods are found, return a 204 No Content status
            if (periods == null || periods.isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            return ResponseEntity.ok(periods);
        } catch (Exception e) {
            logger.error("Error fetching periods for userId: " + userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    /**
     * Create a new period record for a user.
     * 
     * @param userId The ID of the user.
     * @param periodDetails Object containing period and cycle lengths.
     * @return The created Period object.
     */
    @PostMapping("/createFirstPeriod/{userId}")
    public ResponseEntity<Period> createFirstPeriod(@PathVariable Integer userId, @RequestBody Period periodDetails) {
        try {
            // Find the user by userId
            User user = userRepository.findByUserId(userId);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null); // User not found
            }

            // Create a new Period object
            Period newPeriod = new Period();
            newPeriod.setCycleLength(periodDetails.getCycleLength());
            newPeriod.setPeriodLength(periodDetails.getPeriodLength());
            newPeriod.setStartDate(null); // Initially set to null
            newPeriod.setEndDate(null); // Initially set to null
            newPeriod.setOvulationDate(null); // Initially set to null
            newPeriod.setPredictionDate(null); // Initially set to null
            newPeriod.setModifiedDate(LocalDateTime.now());

            // Set the user
            newPeriod.setUser(user);

            // Save the period to the database
            Period savedPeriod = periodRepos.save(newPeriod);

            return ResponseEntity.status(HttpStatus.CREATED).body(savedPeriod);
        } catch (Exception e) {
            logger.error("Error creating period for user with userId: " + userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    @GetMapping("/pattern/{userId}")
    public ResponseEntity<Map<YearMonth, List<Period>>> getPeriodPatternByMonth(@PathVariable Integer userId) {
        List<Period> periods = periodRepos.findPeriodsPatternByUserId(userId);
        
        Map<YearMonth, List<Period>> periodPatternByMonth = periods.stream()
                .filter(period -> Objects.nonNull(period.getStartDate())) // Filter out periods with null startDate
                .collect(Collectors.groupingBy(p -> YearMonth.from(p.getStartDate())));

        return ResponseEntity.ok(periodPatternByMonth);
    }
    
    /**
     * Get cycle length and period length by latest modified dates each month for a specific user.
     *
     * @param userId The ID of the user.
     * @return A map where keys are YearMonth and values are Period objects with the latest modified date.
     */
    @GetMapping("/length/{userId}")
    public ResponseEntity<List<Period>> getPeriodsLengthByUserId(@PathVariable Integer userId) {
        List<Period> periods = periodRepos.findPeriodsLengthByUserId(userId);
        return ResponseEntity.ok(periods);
    }

    @GetMapping("/accuracy")
    public ResponseEntity<Map<String, Double>> calculatePredictionAccuracy() {
        try {
            // Fetch all periods with valid dates
            List<Period> periods = periodRepos.findAllPeriodsWithValidDates();

            // Group periods by user
            Map<User, List<Period>> periodsByUser = periods.stream()
                    .collect(Collectors.groupingBy(Period::getUser));

            // Calculate accuracy for each user
            Map<String, Double> accuracyByUsername = periodsByUser.entrySet().stream()
                    .collect(Collectors.toMap(
                            entry -> {
                                User user = entry.getKey();
                                return user.getUsername() ; // Combine username and ID
                            },
                            entry -> {
                                List<Period> userPeriods = entry.getValue();
                                long totalDaysDifference = 0;
                                int count = 0;

                                // Iterate over periods to calculate the total difference in days
                                for (int i = 0; i < userPeriods.size() - 1; i++) {
                                    Period currentPeriod = userPeriods.get(i);
                                    Period nextPeriod = userPeriods.get(i + 1);

                                    if (currentPeriod.getPredictionDate() != null && nextPeriod.getStartDate() != null) {
                                        long daysDifference = ChronoUnit.DAYS.between(currentPeriod.getPredictionDate(), nextPeriod.getStartDate());
                                        totalDaysDifference += Math.abs(daysDifference); // Absolute value to avoid negative difference
                                        count++;
                                    }
                                }

                                // Calculate accuracy as (1 - (average days difference / cycle length)) * 100
                                double averageDifference = (count > 0) ? (double) totalDaysDifference / count : 0;
                                double cycleLength = userPeriods.get(0).getCycleLength(); // Assuming the cycle length is consistent
                                return 100 - (averageDifference / cycleLength) * 100;
                            }
                    ));

            // Return the accuracy map
            return ResponseEntity.ok(accuracyByUsername);
        } catch (Exception e) {
            logger.error("Error calculating prediction accuracy: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }


//    @GetMapping("/compare/{userId}")
//    public ResponseEntity<String> comparePeriods(@PathVariable Integer userId) {
//        try {
//            // Fetch the latest two periods for comparison
//            List<Period> periods = periodRepos.findLatestTwoPeriodsByUserId(userId);
//
//            if (periods.size() < 2) {
//                return ResponseEntity.ok("Symptom recorded. No past period data available for comparison.");
//            }
//
//            Period latestPeriod = periods.get(0);
//            Period previousPeriod = periods.get(1);
//
//            LocalDate predictedStartDate = previousPeriod.getPredictionDate();
//            LocalDate actualStartDate = latestPeriod.getStartDate();
//            long daysDifference = ChronoUnit.DAYS.between(predictedStartDate, actualStartDate);
//
//            String symptomDescription;
//            if (daysDifference > 0) {
//                symptomDescription = "Period is late by " + daysDifference + " days. Possible causes: stress, hormonal imbalance, etc.";
//            } else if (daysDifference < 0) {
//                symptomDescription = "Period is early by " + Math.abs(daysDifference) + " days. Possible causes: lifestyle changes, health issues, etc.";
//            } else {
//                symptomDescription = "Period is on time.";
//            }
//
//            Symptom symptom = new Symptom();
//            symptom.setUser(latestPeriod.getUser());
//            symptom.setPeriod(latestPeriod);
//            symptom.setSymptom(symptomDescription);
//            symptom.setDate(LocalDateTime.now());
//
//            symptomRepository.save(symptom);
//
//            return ResponseEntity.ok(symptomDescription);
//
//        } catch (Exception e) {
//            logger.error("Error comparing periods for user with userId {}: {}", userId, e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("An error occurred while comparing the periods.");
//        }
//    }

}
