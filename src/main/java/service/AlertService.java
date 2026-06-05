package service;

import model.LogEntry;

public class AlertService {

    public AlertService() {}

    /**
     * Checks if a log entry triggers any active user alerts.
     */
    public void checkAlerts(LogEntry entry) {
        // TODO: Evaluate entry against database alert conditions (e.g., LEVEL=FATAL)
    }
}
