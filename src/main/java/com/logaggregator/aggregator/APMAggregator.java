package com.logaggregator.aggregator;

import com.logaggregator.model.LogEntry;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.*;

/**
 * Aggregator for APM (Application Performance Metrics) logs
 * Calculates minimum, median, average, and maximum for each metric
 */
public class APMAggregator implements LogAggregatorStrategy {

    @Override
    public JsonElement aggregate(List<LogEntry> logs) {
        JsonObject result = new JsonObject();

        if (logs == null || logs.isEmpty()) {
            return result;
        }

        // Group values by metric type
        Map<String, List<Double>> metricsData = new HashMap<>();

        for (LogEntry log : logs) {
            String metric = log.getField("metric");
            String valueStr = log.getField("value");

            if (metric != null && valueStr != null) {
                try {
                    double value = Double.parseDouble(valueStr);
                    metricsData.computeIfAbsent(metric, k -> new ArrayList<>()).add(value);
                } catch (NumberFormatException e) {
                    // Skip invalid values
                }
            }
        }

        // Calculate aggregations for each metric
        List<String> sortedMetrics = new ArrayList<>(metricsData.keySet());
        Collections.sort(sortedMetrics);

        for (String metric : sortedMetrics) {
            List<Double> values = metricsData.get(metric);
            if (!values.isEmpty()) {
                JsonObject stats = calculateStatistics(values);
                result.add(metric, stats);
            }
        }

        return result;
    }

    /**
     * Calculate statistical metrics for a list of values
     */
    public JsonObject calculateStatistics(List<Double> values) {
        JsonObject stats = new JsonObject();

        if (values.isEmpty()) {
            return stats;
        }

        // Sort values for median calculation
        List<Double> sortedValues = new ArrayList<>(values);
        Collections.sort(sortedValues);

        // Minimum
        stats.addProperty("minimum", sortedValues.get(0));

        // Median
        stats.addProperty("median", calculateMedian(sortedValues));

        // Average
        stats.addProperty("average", calculateAverage(values));

        // Maximum
        stats.addProperty("max", sortedValues.get(sortedValues.size() - 1));

        return stats;
    }

    private double calculateMedian(List<Double> sortedValues) {
        int size = sortedValues.size();
        if (size % 2 == 0) {
            return (sortedValues.get(size / 2 - 1) + sortedValues.get(size / 2)) / 2.0;
        } else {
            return sortedValues.get(size / 2);
        }
    }

    private double calculateAverage(List<Double> values) {
        double sum = 0.0;
        for (double value : values) {
            sum += value;
        }
        return sum / values.size();
    }
}
