package com.logaggregator.aggregator;

import com.logaggregator.model.LogEntry;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.*;

/**
 * Aggregator for Request logs
 * Calculates response time statistics and status code counts per route
 */
public class RequestAggregator implements LogAggregatorStrategy {

    @Override
    public JsonElement aggregate(List<LogEntry> logs) {
        JsonObject result = new JsonObject();

        if (logs == null || logs.isEmpty()) {
            return result;
        }

        // Group data by request URL (API route)
        Map<String, RouteData> routesData = new HashMap<>();

        for (LogEntry log : logs) {
            String url = log.getField("request_url");
            String responseTimeStr = log.getField("response_time_ms");
            String statusCodeStr = log.getField("response_status");

            if (url != null && responseTimeStr != null && statusCodeStr != null) {
                try {
                    double responseTime = Double.parseDouble(responseTimeStr);
                    int statusCode = Integer.parseInt(statusCodeStr);

                    RouteData data = routesData.computeIfAbsent(url, k -> new RouteData());
                    data.addResponseTime(responseTime);
                    data.addStatusCode(statusCode);
                } catch (NumberFormatException e) {
                    // Skip invalid entries
                }
            }
        }

        // Calculate aggregations for each route
        List<String> sortedRoutes = new ArrayList<>(routesData.keySet());
        Collections.sort(sortedRoutes);

        for (String route : sortedRoutes) {
            RouteData data = routesData.get(route);
            JsonObject routeStats = new JsonObject();

            routeStats.add("response_times", calculateResponseTimeStats(data.getResponseTimes()));
            routeStats.add("status_codes", countStatusCodes(data.getStatusCodes()));

            result.add(route, routeStats);
        }

        return result;
    }

    private JsonObject calculateResponseTimeStats(List<Double> responseTimes) {
        JsonObject stats = new JsonObject();

        if (responseTimes.isEmpty()) {
            return stats;
        }

        List<Double> sorted = new ArrayList<>(responseTimes);
        Collections.sort(sorted);

        stats.addProperty("min", sorted.get(0));
        stats.addProperty("50_percentile", calculatePercentile(sorted, 50));
        stats.addProperty("90_percentile", calculatePercentile(sorted, 90));
        stats.addProperty("95_percentile", calculatePercentile(sorted, 95));
        stats.addProperty("99_percentile", calculatePercentile(sorted, 99));
        stats.addProperty("max", sorted.get(sorted.size() - 1));

        return stats;
    }

    /**
     * Calculate percentile of a sorted list of values
     */
    public double calculatePercentile(List<Double> sortedValues, double percentile) {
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

    private JsonObject countStatusCodes(List<Integer> statusCodes) {
        JsonObject counts = new JsonObject();
        counts.addProperty("2XX", 0);
        counts.addProperty("4XX", 0);
        counts.addProperty("5XX", 0);

        for (int code : statusCodes) {
            if (code >= 200 && code < 300) {
                counts.addProperty("2XX", counts.get("2XX").getAsInt() + 1);
            } else if (code >= 400 && code < 500) {
                counts.addProperty("4XX", counts.get("4XX").getAsInt() + 1);
            } else if (code >= 500 && code < 600) {
                counts.addProperty("5XX", counts.get("5XX").getAsInt() + 1);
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

        public void addResponseTime(double time) {
            responseTimes.add(time);
        }

        public void addStatusCode(int code) {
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
