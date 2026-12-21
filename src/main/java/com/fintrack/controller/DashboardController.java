package com.fintrack.controller;

import java.sql.SQLException;

import com.fintrack.model.DashboardSummary;
import com.fintrack.service.DashboardService;
import com.fintrack.session.UserSession;
import com.fintrack.view.DashboardView;

public class DashboardController {

    private final DashboardView dashboardView;
    private final DashboardService dashboardService;
    private final UserSession userSession;

    public DashboardController(
            DashboardView dashboardView,
            UserSession userSession) {

        this.dashboardView = dashboardView;
        this.userSession = userSession;
        this.dashboardService = new DashboardService();
    }

    public void loadDashboardSummary() {

        try {

            long userId = userSession.getUserId();

            DashboardSummary summary =
                    dashboardService.getDashboardSummary(userId);

            dashboardView.setSummary(summary);

        } catch (SQLException e) {

            dashboardView.showMessage(
                "Unable to load financial summary. Please try again."
            );

            e.printStackTrace();

        } catch (IllegalArgumentException e) {

            dashboardView.showMessage(e.getMessage());
        }
    }
}