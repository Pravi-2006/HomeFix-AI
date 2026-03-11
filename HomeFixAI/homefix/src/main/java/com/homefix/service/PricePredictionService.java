package com.homefix.service;

import com.homefix.model.ServiceType;
import com.homefix.model.Worker;
import org.springframework.stereotype.Service;

/**
 * AI Price Prediction Service
 * Calculates estimated price based on:
 * - Service type base price
 * - Worker experience & rating
 * - Day of week (weekends cost more)
 * - Description complexity keywords
 */
@Service
public class PricePredictionService {

    public double predictPrice(ServiceType serviceType, Worker worker, String description, java.time.LocalDate scheduledDate) {
        double basePrice = serviceType.getBasePrice();
        double maxPrice = serviceType.getMaxPrice();

        // Factor 1: Worker experience multiplier
        double expMultiplier = 1.0;
        if (worker != null && worker.getExperienceYears() != null) {
            expMultiplier = 1.0 + (worker.getExperienceYears() * 0.03);
        }

        // Factor 2: Worker rating multiplier
        double ratingMultiplier = 1.0;
        if (worker != null && worker.getRating() != null) {
            ratingMultiplier = 1.0 + ((worker.getRating() - 3.0) * 0.05);
        }

        // Factor 3: Weekend surcharge
        double dayMultiplier = 1.0;
        if (scheduledDate != null) {
            java.time.DayOfWeek day = scheduledDate.getDayOfWeek();
            if (day == java.time.DayOfWeek.SATURDAY || day == java.time.DayOfWeek.SUNDAY) {
                dayMultiplier = 1.2; // 20% weekend surcharge
            }
        }

        // Factor 4: Complexity based on description keywords
        double complexityMultiplier = analyzeDescriptionComplexity(description);

        // Calculate final price
        double estimatedPrice = basePrice * expMultiplier * ratingMultiplier * dayMultiplier * complexityMultiplier;

        // Clamp to max price
        estimatedPrice = Math.min(estimatedPrice, maxPrice);
        estimatedPrice = Math.max(estimatedPrice, basePrice);

        // Round to nearest 10
        return Math.round(estimatedPrice / 10.0) * 10.0;
    }

    private double analyzeDescriptionComplexity(String description) {
        if (description == null || description.isEmpty()) return 1.0;

        String lower = description.toLowerCase();
        double multiplier = 1.0;

        // High complexity keywords
        if (lower.contains("emergency") || lower.contains("urgent")) multiplier += 0.3;
        if (lower.contains("major") || lower.contains("replace") || lower.contains("install")) multiplier += 0.2;
        if (lower.contains("pipe burst") || lower.contains("short circuit") || lower.contains("rewire")) multiplier += 0.25;

        // Low complexity keywords
        if (lower.contains("minor") || lower.contains("small") || lower.contains("quick")) multiplier -= 0.1;
        if (lower.contains("fix") || lower.contains("check") || lower.contains("inspect")) multiplier -= 0.05;

        return Math.max(multiplier, 0.8);
    }

    // Quick estimate without worker
    public double quickEstimate(ServiceType serviceType) {
        return serviceType.getBasePrice() + ((serviceType.getMaxPrice() - serviceType.getBasePrice()) * 0.4);
    }
}
