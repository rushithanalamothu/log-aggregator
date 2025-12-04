package com.logaggregator.aggregator;

import com.logaggregator.model.LogEntry;
import com.logaggregator.model.LogType;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit tests for RequestAggregator
 * Tests percentiles and status code buckets
 */
@DisplayName("Request Aggregator Tests")
class RequestAggregatorTest {
    private RequestAggregator aggregator;

    @BeforeEach
    void setUp() {
        aggregator = new RequestAggregator();
    }

    @Test
    @DisplayName("Calculate response time percentiles")
    void testResponseTimePercentiles() {
        List<LogEntry> logs = new ArrayList<>();
        // Create 10 requests with response times from 100 to 1000 (step of 100)
        for (int i = 1; i <= 10; i++) {
            logs.add(createRequestEntry("/api/test", "GET", String.valueOf(i * 100), "200"));
        }

        JsonElement result = aggregator.aggregate(logs);
        JsonObject routeStats = result.getAsJsonObject().getAsJsonObject("/api/test");
        JsonObject responseTimes = routeStats.getAsJsonObject("response_times");

        assertEquals(100.0, responseTimes.get("min").getAsDouble());
        assertEquals(500.0, responseTimes.get("50_percentile").getAsDouble());
        assertEquals(900.0, responseTimes.get("90_percentile").getAsDouble());
        assertEquals(1000.0, responseTimes.get("95_percentile").getAsDouble());
        assertEquals(1000.0, responseTimes.get("99_percentile").getAsDouble());
        assertEquals(1000.0, responseTimes.get("max").getAsDouble());
    }

    @Test
    @DisplayName("Count 2XX status codes correctly")
    void testCount2XXStatusCodes() {
        List<LogEntry> logs = Arrays.asList(
            createRequestEntry("/api/status", "GET", "100", "200"),
            createRequestEntry("/api/status", "GET", "150", "201"),
            createRequestEntry("/api/status", "GET", "120", "204")
        );

        JsonElement result = aggregator.aggregate(logs);
        JsonObject statusCodes = result.getAsJsonObject()
            .getAsJsonObject("/api/status")
            .getAsJsonObject("status_codes");

        assertEquals(3, statusCodes.get("2XX").getAsInt());
        assertEquals(0, statusCodes.get("4XX").getAsInt());
        assertEquals(0, statusCodes.get("5XX").getAsInt());
    }

    @Test
    @DisplayName("Count 4XX status codes correctly")
    void testCount4XXStatusCodes() {
        List<LogEntry> logs = Arrays.asList(
            createRequestEntry("/api/notfound", "GET", "50", "404"),
            createRequestEntry("/api/notfound", "GET", "60", "400"),
            createRequestEntry("/api/notfound", "GET", "45", "403")
        );

        JsonElement result = aggregator.aggregate(logs);
        JsonObject statusCodes = result.getAsJsonObject()
            .getAsJsonObject("/api/notfound")
            .getAsJsonObject("status_codes");

        assertEquals(0, statusCodes.get("2XX").getAsInt());
        assertEquals(3, statusCodes.get("4XX").getAsInt());
        assertEquals(0, statusCodes.get("5XX").getAsInt());
    }

    @Test
    @DisplayName("Count 5XX status codes correctly")
    void testCount5XXStatusCodes() {
        List<LogEntry> logs = Arrays.asList(
            createRequestEntry("/api/error", "POST", "500", "500"),
            createRequestEntry("/api/error", "POST", "450", "503"),
            createRequestEntry("/api/error", "POST", "600", "502")
        );

        JsonElement result = aggregator.aggregate(logs);
        JsonObject statusCodes = result.getAsJsonObject()
            .getAsJsonObject("/api/error")
            .getAsJsonObject("status_codes");

        assertEquals(0, statusCodes.get("2XX").getAsInt());
        assertEquals(0, statusCodes.get("4XX").getAsInt());
        assertEquals(3, statusCodes.get("5XX").getAsInt());
    }

    @Test
    @DisplayName("Count mixed status codes correctly")
    void testCountMixedStatusCodes() {
        List<LogEntry> logs = Arrays.asList(
            createRequestEntry("/api/mixed", "GET", "100", "200"),
            createRequestEntry("/api/mixed", "GET", "150", "200"),
            createRequestEntry("/api/mixed", "GET", "50", "404"),
            createRequestEntry("/api/mixed", "GET", "500", "500")
        );

        JsonElement result = aggregator.aggregate(logs);
        JsonObject statusCodes = result.getAsJsonObject()
            .getAsJsonObject("/api/mixed")
            .getAsJsonObject("status_codes");

        assertEquals(2, statusCodes.get("2XX").getAsInt());
        assertEquals(1, statusCodes.get("4XX").getAsInt());
        assertEquals(1, statusCodes.get("5XX").getAsInt());
    }

    @Test
    @DisplayName("Aggregate multiple routes separately")
    void testMultipleRoutes() {
        List<LogEntry> logs = Arrays.asList(
            createRequestEntry("/api/status", "GET", "100", "200"),
            createRequestEntry("/api/update", "POST", "200", "202"),
            createRequestEntry("/api/status", "GET", "150", "200")
        );

        JsonElement result = aggregator.aggregate(logs);
        JsonObject resultObj = result.getAsJsonObject();

        assertTrue(resultObj.has("/api/status"));
        assertTrue(resultObj.has("/api/update"));

        JsonObject statusRoute = resultObj.getAsJsonObject("/api/status");
        assertEquals(100.0, statusRoute.getAsJsonObject("response_times").get("min").getAsDouble());

        JsonObject updateRoute = resultObj.getAsJsonObject("/api/update");
        assertEquals(200.0, updateRoute.getAsJsonObject("response_times").get("min").getAsDouble());
    }

    @Test
    @DisplayName("Test percentile calculations with real data")
    void testPercentileCalculations() {
        List<LogEntry> logs = new ArrayList<>();
        // Create 10 requests with response times from 100 to 1000 (step of 100)
        for (int i = 1; i <= 10; i++) {
            logs.add(createRequestEntry("/api/test", "GET", String.valueOf(i * 100), "200"));
        }

        JsonElement result = aggregator.aggregate(logs);
        JsonObject routeStats = result.getAsJsonObject().getAsJsonObject("/api/test");
        JsonObject responseTimes = routeStats.getAsJsonObject("response_times");

        // Verify percentiles are calculated correctly
        assertTrue(responseTimes.get("50_percentile").getAsDouble() >= 400.0);
        assertTrue(responseTimes.get("90_percentile").getAsDouble() >= 800.0);
    }

    @Test
    @DisplayName("Handle single request")
    void testSingleRequest() {
        List<LogEntry> logs = Collections.singletonList(
            createRequestEntry("/api/single", "GET", "123", "200")
        );

        JsonElement result = aggregator.aggregate(logs);
        JsonObject routeStats = result.getAsJsonObject().getAsJsonObject("/api/single");
        JsonObject responseTimes = routeStats.getAsJsonObject("response_times");

        assertEquals(123.0, responseTimes.get("min").getAsDouble());
        assertEquals(123.0, responseTimes.get("50_percentile").getAsDouble());
        assertEquals(123.0, responseTimes.get("max").getAsDouble());
    }

    @Test
    @DisplayName("Handle empty log list")
    void testEmptyLogList() {
        List<LogEntry> logs = new ArrayList<>();
        JsonElement result = aggregator.aggregate(logs);

        assertTrue(result.getAsJsonObject().size() == 0);
    }

    @Test
    @DisplayName("Handle null log list")
    void testNullLogList() {
        JsonElement result = aggregator.aggregate(null);

        assertTrue(result.getAsJsonObject().size() == 0);
    }

    @Test
    @DisplayName("Skip entries with invalid response times")
    void testSkipInvalidResponseTimes() {
        List<LogEntry> logs = Arrays.asList(
            createRequestEntry("/api/test", "GET", "100", "200"),
            createRequestEntry("/api/test", "GET", "invalid", "200"),
            createRequestEntry("/api/test", "GET", "200", "200")
        );

        JsonElement result = aggregator.aggregate(logs);
        JsonObject responseTimes = result.getAsJsonObject()
            .getAsJsonObject("/api/test")
            .getAsJsonObject("response_times");

        // Should only count the two valid response times
        assertEquals(100.0, responseTimes.get("min").getAsDouble());
        assertEquals(200.0, responseTimes.get("max").getAsDouble());
    }

    @Test
    @DisplayName("Skip entries with invalid status codes")
    void testSkipInvalidStatusCodes() {
        List<LogEntry> logs = Arrays.asList(
            createRequestEntry("/api/test", "GET", "100", "200"),
            createRequestEntry("/api/test", "GET", "150", "invalid"),
            createRequestEntry("/api/test", "GET", "120", "404")
        );

        JsonElement result = aggregator.aggregate(logs);
        JsonObject statusCodes = result.getAsJsonObject()
            .getAsJsonObject("/api/test")
            .getAsJsonObject("status_codes");

        // Should only count the two valid entries
        assertEquals(1, statusCodes.get("2XX").getAsInt());
        assertEquals(1, statusCodes.get("4XX").getAsInt());
    }

    @Test
    @DisplayName("Routes are sorted alphabetically in output")
    void testRoutesSorted() {
        List<LogEntry> logs = Arrays.asList(
            createRequestEntry("/home", "GET", "100", "200"),
            createRequestEntry("/api/status", "GET", "150", "200"),
            createRequestEntry("/api/update", "POST", "200", "200")
        );

        JsonElement result = aggregator.aggregate(logs);
        JsonObject resultObj = result.getAsJsonObject();

        List<String> keys = new ArrayList<>(resultObj.keySet());
        assertEquals("/api/status", keys.get(0));
        assertEquals("/api/update", keys.get(1));
        assertEquals("/home", keys.get(2));
    }

    private LogEntry createRequestEntry(String url, String method, String responseTime, String statusCode) {
        Map<String, String> fields = new HashMap<>();
        fields.put("request_url", url);
        fields.put("request_method", method);
        fields.put("response_time_ms", responseTime);
        fields.put("response_status", statusCode);
        return new LogEntry(fields, LogType.REQUEST);
    }
}

