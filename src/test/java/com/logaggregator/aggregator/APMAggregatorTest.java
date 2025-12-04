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
 * JUnit tests for APMAggregator
 * Tests min, median, average, max calculations
 */
@DisplayName("APM Aggregator Tests")
class APMAggregatorTest {
    private APMAggregator aggregator;

    @BeforeEach
    void setUp() {
        aggregator = new APMAggregator();
    }

    @Test
    @DisplayName("Calculate statistics for single metric with multiple values")
    void testSingleMetricMultipleValues() {
        List<LogEntry> logs = Arrays.asList(
            createAPMEntry("cpu_usage_percent", "65"),
            createAPMEntry("cpu_usage_percent", "72"),
            createAPMEntry("cpu_usage_percent", "68"),
            createAPMEntry("cpu_usage_percent", "70")
        );

        JsonElement result = aggregator.aggregate(logs);
        JsonObject cpuStats = result.getAsJsonObject().getAsJsonObject("cpu_usage_percent");

        assertEquals(65.0, cpuStats.get("minimum").getAsDouble());
        assertEquals(69.0, cpuStats.get("median").getAsDouble()); // (68+70)/2
        assertEquals(68.75, cpuStats.get("average").getAsDouble()); // (65+72+68+70)/4
        assertEquals(72.0, cpuStats.get("max").getAsDouble());
    }

    @Test
    @DisplayName("Calculate statistics for multiple metrics")
    void testMultipleMetrics() {
        List<LogEntry> logs = Arrays.asList(
            createAPMEntry("cpu_usage_percent", "60"),
            createAPMEntry("cpu_usage_percent", "80"),
            createAPMEntry("memory_usage_percent", "50"),
            createAPMEntry("memory_usage_percent", "70")
        );

        JsonElement result = aggregator.aggregate(logs);
        JsonObject resultObj = result.getAsJsonObject();

        assertTrue(resultObj.has("cpu_usage_percent"));
        assertTrue(resultObj.has("memory_usage_percent"));

        JsonObject cpuStats = resultObj.getAsJsonObject("cpu_usage_percent");
        assertEquals(60.0, cpuStats.get("minimum").getAsDouble());
        assertEquals(80.0, cpuStats.get("max").getAsDouble());

        JsonObject memStats = resultObj.getAsJsonObject("memory_usage_percent");
        assertEquals(50.0, memStats.get("minimum").getAsDouble());
        assertEquals(70.0, memStats.get("max").getAsDouble());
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
    @DisplayName("Handle single value")
    void testSingleValue() {
        List<LogEntry> logs = Collections.singletonList(
            createAPMEntry("cpu_usage_percent", "75")
        );

        JsonElement result = aggregator.aggregate(logs);
        JsonObject cpuStats = result.getAsJsonObject().getAsJsonObject("cpu_usage_percent");

        assertEquals(75.0, cpuStats.get("minimum").getAsDouble());
        assertEquals(75.0, cpuStats.get("median").getAsDouble());
        assertEquals(75.0, cpuStats.get("average").getAsDouble());
        assertEquals(75.0, cpuStats.get("max").getAsDouble());
    }

    @Test
    @DisplayName("Handle floating point values")
    void testFloatingPointValues() {
        List<LogEntry> logs = Arrays.asList(
            createAPMEntry("cpu_usage_percent", "65.5"),
            createAPMEntry("cpu_usage_percent", "72.3"),
            createAPMEntry("cpu_usage_percent", "68.7")
        );

        JsonElement result = aggregator.aggregate(logs);
        JsonObject cpuStats = result.getAsJsonObject().getAsJsonObject("cpu_usage_percent");

        assertEquals(65.5, cpuStats.get("minimum").getAsDouble());
        assertEquals(72.3, cpuStats.get("max").getAsDouble());
    }

    @Test
    @DisplayName("Skip entries with invalid numeric values")
    void testSkipInvalidValues() {
        List<LogEntry> logs = Arrays.asList(
            createAPMEntry("cpu_usage_percent", "65"),
            createAPMEntry("cpu_usage_percent", "invalid"),
            createAPMEntry("cpu_usage_percent", "72")
        );

        JsonElement result = aggregator.aggregate(logs);
        JsonObject cpuStats = result.getAsJsonObject().getAsJsonObject("cpu_usage_percent");

        // Should only count the two valid values
        assertEquals(65.0, cpuStats.get("minimum").getAsDouble());
        assertEquals(72.0, cpuStats.get("max").getAsDouble());
    }

    @Test
    @DisplayName("Metrics are sorted alphabetically in output")
    void testMetricsSorted() {
        List<LogEntry> logs = Arrays.asList(
            createAPMEntry("memory_usage_percent", "50"),
            createAPMEntry("cpu_usage_percent", "60"),
            createAPMEntry("disk_usage_percent", "40")
        );

        JsonElement result = aggregator.aggregate(logs);
        JsonObject resultObj = result.getAsJsonObject();

        List<String> keys = new ArrayList<>(resultObj.keySet());
        assertEquals("cpu_usage_percent", keys.get(0));
        assertEquals("disk_usage_percent", keys.get(1));
        assertEquals("memory_usage_percent", keys.get(2));
    }

    private LogEntry createAPMEntry(String metric, String value) {
        Map<String, String> fields = new HashMap<>();
        fields.put("metric", metric);
        fields.put("value", value);
        return new LogEntry(fields, LogType.APM);
    }
}
