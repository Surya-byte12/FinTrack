
package com.fintrack.service;

import java.sql.SQLException;

import com.fintrack.model.DashboardSummary;
import com.fintrack.repository.DashboardRepository;

public class DashboardService {

    private final DashboardRepository dashboardRepository;

    public DashboardService() {
        this.dashboardRepository = new DashboardRepository();
    }

    public DashboardSummary getDashboardSummary(long userId)
            throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid user ID"
            );
        }

        return dashboardRepository.getSummary(userId);
    }
}
