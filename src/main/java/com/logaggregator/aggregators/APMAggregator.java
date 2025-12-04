package com.logaggregator.aggregators;

import com.logaggregator.models.LogEntry;

import java.util.*;

/**
 * Aggregator for APM (Application Performance Metrics) logs
 */
public class APMAggregator {

    /**
     * Aggregate APM logs by metric type
     * Calculates minimum, median, average, and maximum for each metric
     */
    public Map<String, Map<String, Double>> aggregate(List<LogEntry> logs) {
        Map<String, Map<String, Double>> result = new TreeMap<>();

        if (logs == null || logs.isEmpty()) {
            return result;
        }

        // Group values by metric type
        Map<String, List<Double>> metricsData = new HashMap<>();

        for (LogEntry log : logs) {
            String metric = log.getString("metric");
            Double value = log.getDouble("value");

            if (metric != null && value != null) {
                metricsData.computeIfAbsent(metric, k -> new ArrayList<>()).add(value);
            }
        }

        // Calculate aggregations for each metric
        for (Map.Entry<String, List<Double>> entry : metricsData.entrySet()) {
            String metric = entry.getKey();
            List<Double> values = entry.getValue();

            if (!values.isEmpty()) {
                Map<String, Double> stats = new LinkedHashMap<>();
                stats.put("minimum", calculateMin(values));
                stats.put("median", calculateMedian(values));
                stats.put("average", calculateAverage(values));
                stats.put("max", calculateMax(values));

                result.put(metric, stats);
            }
        }

        return result;
    }

    private double calculateMin(List<Double> values) {
        return values.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
    }

    private double calculateMax(List<Double> values) {
        return values.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
    }

    private double calculateAverage(List<Double> values) {
        return values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    private double calculateMedian(List<Double> values) {
        if (values.isEmpty()) {
            return 0.0;
        }

        List<Double> sorted = new ArrayList<>(values);
        Collections.sort(sorted);

        int size = sorted.size();
        if (size % 2 == 0) {
            return (sorted.get(size / 2 - 1) + sorted.get(size / 2)) / 2.0;
        } else {
            return sorted.get(size / 2);
        }
    }
}
