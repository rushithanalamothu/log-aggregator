package com.logaggregator.aggregator;

import com.logaggregator.model.LogEntry;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.*;

/**
 * Aggregator for Application logs
 * Counts logs by severity level (ERROR, WARNING, INFO, DEBUG, etc.)
 */
public class ApplicationAggregator implements LogAggregatorStrategy {

    @Override
    public JsonElement aggregate(List<LogEntry> logs) {
        JsonObject result = new JsonObject();

        if (logs == null || logs.isEmpty()) {
            return result;
        }

        // Count logs by severity level
        Map<String, Integer> levelCounts = new HashMap<>();

        for (LogEntry log : logs) {
            String level = log.getField("level");
            if (level != null) {
                level = level.toUpperCase();
                levelCounts.put(level, levelCounts.getOrDefault(level, 0) + 1);
            }
        }

        // Sort by level name for consistent output
        List<String> sortedLevels = new ArrayList<>(levelCounts.keySet());
        Collections.sort(sortedLevels);

        for (String level : sortedLevels) {
            result.addProperty(level, levelCounts.get(level));
        }

        return result;
    }
}
