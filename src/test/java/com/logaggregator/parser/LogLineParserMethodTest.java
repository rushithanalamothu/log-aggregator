package com.logaggregator.parser;

import com.logaggregator.model.LogType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit tests for LogLineParser individual methods
 * Tests parseKeyValuePairs and classifyLog methods
 */
@DisplayName("LogLineParser Method Tests")
class LogLineParserMethodTest {
    private LogLineParser parser;

    @BeforeEach
    void setUp() {
        parser = new LogLineParser();
    }

    @Test
    @DisplayName("parseKeyValuePairs with simple pairs")
    void testParseKeyValuePairsSimple() {
        String line = "key1=value1 key2=value2";
        Map<String, String> result = parser.parseKeyValuePairs(line);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("value1", result.get("key1"));
        assertEquals("value2", result.get("key2"));
    }

    @Test
    @DisplayName("parseKeyValuePairs with quoted values")
    void testParseKeyValuePairsQuoted() {
        String line = "message=\"This is quoted\" level=INFO";
        Map<String, String> result = parser.parseKeyValuePairs(line);

        assertEquals("This is quoted", result.get("message"));
        assertEquals("INFO", result.get("level"));
    }

    @Test
    @DisplayName("parseKeyValuePairs with special characters in quotes")
    void testParseKeyValuePairsSpecialChars() {
        String line = "message=\"Error: connection failed!\" code=500";
        Map<String, String> result = parser.parseKeyValuePairs(line);

        assertEquals("Error: connection failed!", result.get("message"));
        assertEquals("500", result.get("code"));
    }

    @Test
    @DisplayName("parseKeyValuePairs with numbers")
    void testParseKeyValuePairsNumbers() {
        String line = "port=8080 timeout=30 connections=100";
        Map<String, String> result = parser.parseKeyValuePairs(line);

        assertEquals("8080", result.get("port"));
        assertEquals("30", result.get("timeout"));
        assertEquals("100", result.get("connections"));
    }

    @Test
    @DisplayName("parseKeyValuePairs with floating point numbers")
    void testParseKeyValuePairsFloats() {
        String line = "value=72.5 percentage=98.7";
        Map<String, String> result = parser.parseKeyValuePairs(line);

        assertEquals("72.5", result.get("value"));
        assertEquals("98.7", result.get("percentage"));
    }

    @Test
    @DisplayName("parseKeyValuePairs with URLs")
    void testParseKeyValuePairsUrls() {
        String line = "request_url=/api/status response_status=200";
        Map<String, String> result = parser.parseKeyValuePairs(line);

        assertEquals("/api/status", result.get("request_url"));
        assertEquals("200", result.get("response_status"));
    }

    @Test
    @DisplayName("parseKeyValuePairs with timestamps")
    void testParseKeyValuePairsTimestamps() {
        String line = "timestamp=2024-02-24T16:22:15Z host=server1";
        Map<String, String> result = parser.parseKeyValuePairs(line);

        assertEquals("2024-02-24T16:22:15Z", result.get("timestamp"));
        assertEquals("server1", result.get("host"));
    }

    @Test
    @DisplayName("parseKeyValuePairs with empty string returns empty map")
    void testParseKeyValuePairsEmpty() {
        String line = "";
        Map<String, String> result = parser.parseKeyValuePairs(line);

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    @DisplayName("parseKeyValuePairs with only spaces returns empty map")
    void testParseKeyValuePairsOnlySpaces() {
        String line = "     ";
        Map<String, String> result = parser.parseKeyValuePairs(line);

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    @DisplayName("parseKeyValuePairs with malformed pairs ignores them")
    void testParseKeyValuePairsMalformed() {
        String line = "valid=value invalid another=valid2";
        Map<String, String> result = parser.parseKeyValuePairs(line);

        // Should only parse valid key=value pairs
        assertTrue(result.containsKey("valid"));
        assertTrue(result.containsKey("another"));
        assertFalse(result.containsKey("invalid"));
    }

    @Test
    @DisplayName("classifyLog identifies APM log correctly")
    void testClassifyLogAPM() {
        Map<String, String> fields = new HashMap<>();
        fields.put("metric", "cpu_usage_percent");
        fields.put("value", "75");
        
        LogType result = parser.classifyLog(fields);
        assertEquals(LogType.APM, result);
    }

    @Test
    @DisplayName("classifyLog identifies Application log correctly")
    void testClassifyLogApplication() {
        Map<String, String> fields = new HashMap<>();
        fields.put("level", "ERROR");
        fields.put("message", "Test error");
        
        LogType result = parser.classifyLog(fields);
        assertEquals(LogType.APPLICATION, result);
    }

    @Test
    @DisplayName("classifyLog identifies Request log correctly")
    void testClassifyLogRequest() {
        Map<String, String> fields = new HashMap<>();
        fields.put("request_method", "GET");
        fields.put("request_url", "/api/status");
        fields.put("response_status", "200");
        fields.put("response_time_ms", "100");
        
        LogType result = parser.classifyLog(fields);
        assertEquals(LogType.REQUEST, result);
    }

    @Test
    @DisplayName("classifyLog returns UNKNOWN for incomplete APM log")
    void testClassifyLogIncompleteAPM() {
        Map<String, String> fields = new HashMap<>();
        fields.put("metric", "cpu_usage_percent");
        // Missing 'value' field
        
        LogType result = parser.classifyLog(fields);
        assertEquals(LogType.UNKNOWN, result);
    }

    @Test
    @DisplayName("classifyLog returns UNKNOWN for incomplete Request log")
    void testClassifyLogIncompleteRequest() {
        Map<String, String> fields = new HashMap<>();
        fields.put("request_method", "GET");
        fields.put("request_url", "/api/status");
        // Missing response_status and response_time_ms
        
        LogType result = parser.classifyLog(fields);
        assertEquals(LogType.UNKNOWN, result);
    }

    @Test
    @DisplayName("classifyLog returns UNKNOWN for empty fields")
    void testClassifyLogEmptyFields() {
        Map<String, String> fields = new HashMap<>();
        
        LogType result = parser.classifyLog(fields);
        assertEquals(LogType.UNKNOWN, result);
    }

    @Test
    @DisplayName("classifyLog prioritizes APM over Application if both match")
    void testClassifyLogPriorityAPM() {
        Map<String, String> fields = new HashMap<>();
        fields.put("metric", "cpu_usage_percent");
        fields.put("value", "75");
        fields.put("level", "INFO");  // Also has level field
        
        // APM should take priority
        LogType result = parser.classifyLog(fields);
        assertEquals(LogType.APM, result);
    }

    @Test
    @DisplayName("classifyLog prioritizes Application over Request if both match")
    void testClassifyLogPriorityApplication() {
        Map<String, String> fields = new HashMap<>();
        fields.put("level", "INFO");
        fields.put("request_method", "GET");
        fields.put("request_url", "/api/test");
        fields.put("response_status", "200");
        fields.put("response_time_ms", "100");
        
        // Application should take priority over Request
        LogType result = parser.classifyLog(fields);
        assertEquals(LogType.APPLICATION, result);
    }

    @Test
    @DisplayName("parseKeyValuePairs handles equals sign in quoted value")
    void testParseKeyValuePairsEqualsInQuote() {
        String line = "message=\"value=something\" key=value";
        Map<String, String> result = parser.parseKeyValuePairs(line);

        assertEquals("value=something", result.get("message"));
        assertEquals("value", result.get("key"));
    }

    @Test
    @DisplayName("parseKeyValuePairs handles multiple spaces between pairs")
    void testParseKeyValuePairsMultipleSpaces() {
        String line = "key1=value1    key2=value2      key3=value3";
        Map<String, String> result = parser.parseKeyValuePairs(line);

        assertEquals(3, result.size());
        assertEquals("value1", result.get("key1"));
        assertEquals("value2", result.get("key2"));
        assertEquals("value3", result.get("key3"));
    }

    @Test
    @DisplayName("parseKeyValuePairs with underscore in keys")
    void testParseKeyValuePairsUnderscoreKeys() {
        String line = "request_method=GET response_status=200 response_time_ms=150";
        Map<String, String> result = parser.parseKeyValuePairs(line);

        assertEquals("GET", result.get("request_method"));
        assertEquals("200", result.get("response_status"));
        assertEquals("150", result.get("response_time_ms"));
    }

    @Test
    @DisplayName("parseKeyValuePairs with hyphen in values")
    void testParseKeyValuePairsHyphenValues() {
        String line = "timestamp=2024-02-24T16:22:15Z iso-date=2024-02-24";
        Map<String, String> result = parser.parseKeyValuePairs(line);

        assertEquals("2024-02-24T16:22:15Z", result.get("timestamp"));
    }
}

