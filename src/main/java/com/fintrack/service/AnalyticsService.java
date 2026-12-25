
package com.fintrack.service;

import com.fintrack.model.AnalyticsSummary;
import com.fintrack.repository.AnalyticsRepository;

import java.sql.SQLException;

public class AnalyticsService {

    private final AnalyticsRepository analyticsRepository;

    public AnalyticsService() {
        this.analyticsRepository = new AnalyticsRepository();
    }

    public AnalyticsSummary getAnalyticsSummary(long userId)
            throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        return analyticsRepository.getAnalyticsSummary(userId);
    }
}