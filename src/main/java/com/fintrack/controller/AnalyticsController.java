
package com.fintrack.controller;

import com.fintrack.model.AnalyticsSummary;
import com.fintrack.service.AnalyticsService;
import com.fintrack.session.UserSession;
import com.fintrack.view.AnalyticsView;

import java.sql.SQLException;

public class AnalyticsController {

    private final AnalyticsView view;
    private final AnalyticsService analyticsService;
    private final UserSession userSession;

    public AnalyticsController(
            AnalyticsView view,
            UserSession userSession) {

        this.view = view;
        this.userSession = userSession;
        this.analyticsService = new AnalyticsService();

        initialize();
    }

    private void initialize() {
        loadAnalytics();
    }

    public void loadAnalytics() {

        try {
            long userId = userSession.getUserId();

            AnalyticsSummary summary =
                    analyticsService.getAnalyticsSummary(userId);

            view.setAnalyticsSummary(summary);

        } catch (SQLException | IllegalArgumentException e) {

            view.showMessage(
                    "Unable to load analytics: " + e.getMessage()
            );
        }
    }
}
