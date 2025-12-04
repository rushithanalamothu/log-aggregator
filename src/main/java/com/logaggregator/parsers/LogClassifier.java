package com.logaggregator.parsers;

import com.logaggregator.models.LogEntry;
import com.logaggregator.models.LogType;

/**
 * Classifies log entries into different types based on their keys
 */
public class LogClassifier {
    
    /**
     * Classify a log entry based on its keys
     * @param entry The log entry to classify
     * @return The type of log (APM, APPLICATION, REQUEST, or UNKNOWN)
     */
    public LogType classify(LogEntry entry) {
        if (entry == null) {
            return LogType.UNKNOWN;
        }
        
        // APM logs have 'metric' and 'value' keys
        if (entry.containsAllKeys("metric", "value")) {
            return LogType.APM;
        }
        
        // Application logs have 'level' key
        if (entry.containsKey("level")) {
            return LogType.APPLICATION;
        }
        
        // Request logs have request_method, request_url, response_status, response_time_ms
        if (entry.containsAllKeys("request_method", "request_url", "response_status", "response_time_ms")) {
            return LogType.REQUEST;
        }
        
        return LogType.UNKNOWN;
    }
}

