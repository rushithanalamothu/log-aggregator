package com.logaggregator.aggregators;

import com.logaggregator.models.LogEntry;

import java.util.*;

/**
 * Aggregator for Application logs
 */
public class ApplicationAggregator {

    /**
     * Aggregate Application logs by severity level
     * Returns count of logs by level (ERROR, WARNING, INFO, DEBUG, etc.)
     */
    public Map<String, Integer> aggregate(List<LogEntry> logs) {
        Map<String, Integer> result = new TreeMap<>();

        if (logs == null || logs.isEmpty()) {
            return result;
        }

        // Count logs by severity level
        for (LogEntry log : logs) {
            String level = log.getString("level");
            if (level != null) {
                level = level.toUpperCase();
                result.put(level, result.getOrDefault(level, 0) + 1);
            }
        }

        return result;
    }
}
