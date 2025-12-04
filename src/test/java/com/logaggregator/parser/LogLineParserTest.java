package com.logaggregator.parser;

import com.logaggregator.model.LogEntry;
import com.logaggregator.model.LogType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit tests for LogLineParser
 * Tests parsing of keys, quoted messages, and corrupted lines
 */
@DisplayName("LogLineParser Tests")
class LogLineParserTest {
    private LogLineParser parser;

    @BeforeEach
    void setUp() {
        parser = new LogLineParser();
    }

    @Test
    @DisplayName("Parse simple key-value pairs")
    void testParseSimpleKeyValuePairs() {
        String line = "key1=value1 key2=value2 key3=value3";
        Map<String, String> fields = parser.parseKeyValuePairs(line);

        assertEquals(3, fields.size());
        assertEquals("value1", fields.get("key1"));
        assertEquals("value2", fields.get("key2"));
        assertEquals("value3", fields.get("key3"));
    }

    @Test
    @DisplayName("Parse quoted values with spaces")
    void testParseQuotedValues() {
        String line = "message=\"This is a quoted message\" level=INFO";
        Map<String, String> fields = parser.parseKeyValuePairs(line);

        assertEquals(2, fields.size());
        assertEquals("This is a quoted message", fields.get("message"));
        assertEquals("INFO", fields.get("level"));
    }

    @Test
    @DisplayName("Parse quoted values with special characters")
    void testParseQuotedValuesWithSpecialChars() {
        String line = "message=\"Error: connection timeout!\" code=5012";
        Map<String, String> fields = parser.parseKeyValuePairs(line);

        assertEquals("Error: connection timeout!", fields.get("message"));
        assertEquals("5012", fields.get("code"));
    }

    @Test
    @DisplayName("Parse APM log line")
    void testParseAPMLog() {
        String line = "timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72";
        LogEntry entry = parser.parseLine(line);

        assertNotNull(entry);
        assertEquals(LogType.APM, entry.getType());
        assertEquals("cpu_usage_percent", entry.getField("metric"));
        assertEquals("72", entry.getField("value"));
        assertEquals("webserver1", entry.getField("host"));
    }

    @Test
    @DisplayName("Parse Application log line")
    void testParseApplicationLog() {
        String line = "timestamp=2024-02-24T16:22:20Z level=INFO message=\"Scheduled maintenance starting\" host=webserver1";
        LogEntry entry = parser.parseLine(line);

        assertNotNull(entry);
        assertEquals(LogType.APPLICATION, entry.getType());
        assertEquals("INFO", entry.getField("level"));
        assertEquals("Scheduled maintenance starting", entry.getField("message"));
    }

    @Test
    @DisplayName("Parse Request log line")
    void testParseRequestLog() {
        String line = "timestamp=2024-02-24T16:22:25Z request_method=POST request_url=\"/api/update\" response_status=202 response_time_ms=200 host=webserver1";
        LogEntry entry = parser.parseLine(line);

        assertNotNull(entry);
        assertEquals(LogType.REQUEST, entry.getType());
        assertEquals("POST", entry.getField("request_method"));
        assertEquals("/api/update", entry.getField("request_url"));
        assertEquals("202", entry.getField("response_status"));
        assertEquals("200", entry.getField("response_time_ms"));
    }

    @Test
    @DisplayName("Handle corrupted line with no key-value pairs")
    void testCorruptedLineNoKeyValue() {
        String line = "this is a corrupted log line with no key=value pairs";
        LogEntry entry = parser.parseLine(line);

        assertNull(entry, "Corrupted line should return null");
    }

    @Test
    @DisplayName("Handle corrupted line with incomplete key-value")
    void testCorruptedLineIncomplete() {
        String line = "incomplete=key another corrupted line";
        LogEntry entry = parser.parseLine(line);

        assertNull(entry, "Line without proper classification should return null");
    }

    @Test
    @DisplayName("Handle empty line")
    void testEmptyLine() {
        String line = "";
        LogEntry entry = parser.parseLine(line);

        assertNull(entry, "Empty line should return null");
    }

    @Test
    @DisplayName("Handle null line")
    void testNullLine() {
        LogEntry entry = parser.parseLine(null);

        assertNull(entry, "Null line should return null");
    }

    @Test
    @DisplayName("Handle whitespace-only line")
    void testWhitespaceOnlyLine() {
        String line = "   \t  \n  ";
        LogEntry entry = parser.parseLine(line);

        assertNull(entry, "Whitespace-only line should return null");
    }

    @Test
    @DisplayName("Classify APM log correctly")
    void testClassifyAPMLog() {
        Map<String, String> fields = Map.of(
            "metric", "cpu_usage_percent",
            "value", "72",
            "host", "webserver1"
        );
        
        LogType type = parser.classifyLog(fields);
        assertEquals(LogType.APM, type);
    }

    @Test
    @DisplayName("Classify Application log correctly")
    void testClassifyApplicationLog() {
        Map<String, String> fields = Map.of(
            "level", "ERROR",
            "message", "Database connection failed"
        );
        
        LogType type = parser.classifyLog(fields);
        assertEquals(LogType.APPLICATION, type);
    }

    @Test
    @DisplayName("Classify Request log correctly")
    void testClassifyRequestLog() {
        Map<String, String> fields = Map.of(
            "request_method", "GET",
            "request_url", "/api/status",
            "response_status", "200",
            "response_time_ms", "100"
        );
        
        LogType type = parser.classifyLog(fields);
        assertEquals(LogType.REQUEST, type);
    }

    @Test
    @DisplayName("Classify unknown log as UNKNOWN")
    void testClassifyUnknownLog() {
        Map<String, String> fields = Map.of(
            "random_key", "random_value",
            "another_key", "another_value"
        );
        
        LogType type = parser.classifyLog(fields);
        assertEquals(LogType.UNKNOWN, type);
    }

    @Test
    @DisplayName("Handle numeric values in parsing")
    void testNumericValues() {
        String line = "port=8080 timeout=30 retries=3";
        Map<String, String> fields = parser.parseKeyValuePairs(line);

        assertEquals("8080", fields.get("port"));
        assertEquals("30", fields.get("timeout"));
        assertEquals("3", fields.get("retries"));
    }

    @Test
    @DisplayName("Parse line with mixed quoted and unquoted values")
    void testMixedQuotedUnquoted() {
        String line = "level=ERROR message=\"Database connection failed\" code=5012 host=webserver1";
        LogEntry entry = parser.parseLine(line);

        assertNotNull(entry);
        assertEquals("ERROR", entry.getField("level"));
        assertEquals("Database connection failed", entry.getField("message"));
        assertEquals("5012", entry.getField("code"));
    }

}
