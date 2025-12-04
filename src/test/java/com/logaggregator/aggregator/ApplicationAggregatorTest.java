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
 * JUnit tests for ApplicationAggregator
 */
@DisplayName("Application Aggregator Tests")
class ApplicationAggregatorTest {
    private ApplicationAggregator aggregator;

    @BeforeEach
    void setUp() {
        aggregator = new ApplicationAggregator();
    }

    @Test
    @DisplayName("Count logs by severity level")
    void testCountBySeverityLevel() {
        List<LogEntry> logs = Arrays.asList(
            createApplicationEntry("ERROR"),
            createApplicationEntry("INFO"),
            createApplicationEntry("ERROR"),
            createApplicationEntry("WARNING"),
            createApplicationEntry("INFO"),
            createApplicationEntry("DEBUG")
        );

        JsonElement result = aggregator.aggregate(logs);
        JsonObject resultObj = result.getAsJsonObject();

        assertEquals(1, resultObj.get("DEBUG").getAsInt());
        assertEquals(2, resultObj.get("ERROR").getAsInt());
        assertEquals(2, resultObj.get("INFO").getAsInt());
        assertEquals(1, resultObj.get("WARNING").getAsInt());
    }

    @Test
    @DisplayName("Handle empty log list")
    void testEmptyLogList() {
        List<LogEntry> logs = new ArrayList<>();
        JsonElement result = aggregator.aggregate(logs);

        assertTrue(result.getAsJsonObject().size() == 0);
    }

    @Test
    @DisplayName("Levels are sorted alphabetically")
    void testLevelsSorted() {
        List<LogEntry> logs = Arrays.asList(
            createApplicationEntry("WARNING"),
            createApplicationEntry("ERROR"),
            createApplicationEntry("INFO"),
            createApplicationEntry("DEBUG")
        );

        JsonElement result = aggregator.aggregate(logs);
        List<String> keys = new ArrayList<>(result.getAsJsonObject().keySet());

        assertEquals("DEBUG", keys.get(0));
        assertEquals("ERROR", keys.get(1));
        assertEquals("INFO", keys.get(2));
        assertEquals("WARNING", keys.get(3));
    }

    private LogEntry createApplicationEntry(String level) {
        Map<String, String> fields = new HashMap<>();
        fields.put("level", level);
        fields.put("message", "Test message");
        return new LogEntry(fields, LogType.APPLICATION);
    }
}
