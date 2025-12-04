package com.logaggregator.aggregators;

import com.logaggregator.models.LogEntry;

import java.util.*;

/**
 * Aggregator for Request logs
 */
public class RequestAggregator {

    /**
     * Aggregate Request logs by API route
     * Calculates response time statistics and status code counts per route
     */
    public Map<String, Map<String, Object>> aggregate(List<LogEntry> logs) {
        Map<String, Map<String, Object>> result = new TreeMap<>();

        if (logs == null || logs.isEmpty()) {
            return result;
        }

        // Group data by request URL (API route)
        Map<String, RouteData> routesData = new HashMap<>();

        for (LogEntry log : logs) {
            String url = log.getString("request_url");
            Double responseTime = log.getDouble("response_time_ms");
            Integer statusCode = log.getInt("response_status");

            if (url != null && responseTime != null && statusCode != null) {
                RouteData data = routesData.computeIfAbsent(url, k -> new RouteData());
                data.addResponseTime(responseTime);
                data.addStatusCode(statusCode);
            }
        }

        // Calculate aggregations for each route
        for (Map.Entry<String, RouteData> entry : routesData.entrySet()) {
            String url = entry.getKey();
            RouteData data = entry.getValue();

            Map<String, Object> routeStats = new LinkedHashMap<>();
            routeStats.put("response_times", calculateResponseTimeStats(data.getResponseTimes()));
            routeStats.put("status_codes", countStatusCodes(data.getStatusCodes()));

            result.put(url, routeStats);
        }

        return result;
    }

    /**
     * Calculate min, max, and percentiles for response times
     */
    private Map<String, Double> calculateResponseTimeStats(List<Double> responseTimes) {
        Map<String, Double> stats = new LinkedHashMap<>();

        if (responseTimes.isEmpty()) {
            return stats;
        }

        List<Double> sorted = new ArrayList<>(responseTimes);
        Collections.sort(sorted);

        stats.put("min", sorted.get(0));
        stats.put("50_percentile", calculatePercentile(sorted, 50));
        stats.put("90_percentile", calculatePercentile(sorted, 90));
        stats.put("95_percentile", calculatePercentile(sorted, 95));
        stats.put("99_percentile", calculatePercentile(sorted, 99));
        stats.put("max", sorted.get(sorted.size() - 1));

        return stats;
    }

    /**
     * Calculate percentile of a sorted list of values
     */
    private double calculatePercentile(List<Double> sortedValues, double percentile) {
        if (sortedValues.isEmpty()) {
            return 0.0;
        }

        double index = (percentile / 100.0) * sortedValues.size();

        if (index == Math.floor(index) && index > 0) {
            return sortedValues.get((int) index - 1);
        } else {
            return sortedValues.get((int) Math.floor(index));
        }
    }

    /**
     * Count status codes by category (2XX, 4XX, 5XX)
     */
    private Map<String, Integer> countStatusCodes(List<Integer> statusCodes) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("2XX", 0);
        counts.put("4XX", 0);
        counts.put("5XX", 0);

        for (Integer code : statusCodes) {
            if (code >= 200 && code < 300) {
                counts.put("2XX", counts.get("2XX") + 1);
            } else if (code >= 400 && code < 500) {
                counts.put("4XX", counts.get("4XX") + 1);
            } else if (code >= 500 && code < 600) {
                counts.put("5XX", counts.get("5XX") + 1);
            }
        }

        return counts;
    }

    /**
     * Helper class to store route data
     */
    private static class RouteData {
        private final List<Double> responseTimes = new ArrayList<>();
        private final List<Integer> statusCodes = new ArrayList<>();

        public void addResponseTime(Double time) {
            responseTimes.add(time);
        }

        public void addStatusCode(Integer code) {
            statusCodes.add(code);
        }

        public List<Double> getResponseTimes() {
            return responseTimes;
        }

        public List<Integer> getStatusCodes() {
            return statusCodes;
        }
    }
}
