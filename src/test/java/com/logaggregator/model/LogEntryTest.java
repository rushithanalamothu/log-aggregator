package com.logaggregator.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit tests for LogEntry class
 * Tests all public methods except getters
 */
@DisplayName("LogEntry Tests")
class LogEntryTest {
    private LogEntry logEntry;
    private Map<String, String> testFields;

    @BeforeEach
    void setUp() {
        testFields = new HashMap<>();
        testFields.put("timestamp", "2024-02-24T16:22:15Z");
        testFields.put("metric", "cpu_usage_percent");
        testFields.put("value", "72");
        testFields.put("host", "webserver1");
        
        logEntry = new LogEntry(testFields, LogType.APM);
    }

    @Test
    @DisplayName("Constructor creates defensive copy of fields")
    void testConstructorDefensiveCopy() {
        Map<String, String> originalFields = new HashMap<>();
        originalFields.put("key1", "value1");
        
        LogEntry entry = new LogEntry(originalFields, LogType.APM);
        
        // Modify original map
        originalFields.put("key2", "value2");
        
        // LogEntry should not be affected
        assertFalse(entry.hasField("key2"));
        assertEquals(1, entry.getFields().size());
    }

    @Test
    @DisplayName("getFields returns defensive copy")
    void testGetFieldsDefensiveCopy() {
        Map<String, String> retrievedFields = logEntry.getFields();
        
        // Modify retrieved map
        retrievedFields.put("newKey", "newValue");
        
        // Original LogEntry should not be affected
        assertFalse(logEntry.hasField("newKey"));
    }

    @Test
    @DisplayName("getField returns correct value for existing field")
    void testGetFieldExisting() {
        String value = logEntry.getField("metric");
        assertEquals("cpu_usage_percent", value);
    }

    @Test
    @DisplayName("getField returns null for non-existing field")
    void testGetFieldNonExisting() {
        String value = logEntry.getField("nonexistent");
        assertNull(value);
    }

    @Test
    @DisplayName("hasField returns true for existing field")
    void testHasFieldTrue() {
        assertTrue(logEntry.hasField("metric"));
        assertTrue(logEntry.hasField("value"));
        assertTrue(logEntry.hasField("host"));
    }

    @Test
    @DisplayName("hasField returns false for non-existing field")
    void testHasFieldFalse() {
        assertFalse(logEntry.hasField("nonexistent"));
        assertFalse(logEntry.hasField("missing"));
        assertFalse(logEntry.hasField(""));
    }

    @Test
    @DisplayName("getFieldOrDefault returns value for existing field")
    void testGetFieldOrDefaultExisting() {
        String value = logEntry.getFieldOrDefault("metric", "default_value");
        assertEquals("cpu_usage_percent", value);
    }

    @Test
    @DisplayName("getFieldOrDefault returns default for non-existing field")
    void testGetFieldOrDefaultNonExisting() {
        String value = logEntry.getFieldOrDefault("nonexistent", "default_value");
        assertEquals("default_value", value);
    }

    @Test
    @DisplayName("getFieldOrDefault returns default for null key")
    void testGetFieldOrDefaultNullKey() {
        String value = logEntry.getFieldOrDefault(null, "default_value");
        assertEquals("default_value", value);
    }

    @Test
    @DisplayName("toString contains type and fields")
    void testToString() {
        String result = logEntry.toString();
        
        assertNotNull(result);
        assertTrue(result.contains("LogEntry"));
        assertTrue(result.contains("type=APM"));
        assertTrue(result.contains("fields="));
    }

    @Test
    @DisplayName("toString for different log types")
    void testToStringDifferentTypes() {
        Map<String, String> appFields = new HashMap<>();
        appFields.put("level", "ERROR");
        appFields.put("message", "Test error");
        
        LogEntry appEntry = new LogEntry(appFields, LogType.APPLICATION);
        String result = appEntry.toString();
        
        assertTrue(result.contains("type=APPLICATION"));
        assertTrue(result.contains("level"));
    }

    @Test
    @DisplayName("LogEntry with empty fields map")
    void testEmptyFieldsMap() {
        Map<String, String> emptyFields = new HashMap<>();
        LogEntry emptyEntry = new LogEntry(emptyFields, LogType.UNKNOWN);
        
        assertEquals(0, emptyEntry.getFields().size());
        assertEquals(LogType.UNKNOWN, emptyEntry.getType());
        assertFalse(emptyEntry.hasField("anything"));
        assertNull(emptyEntry.getField("anything"));
    }

    @Test
    @DisplayName("LogEntry with single field")
    void testSingleField() {
        Map<String, String> singleField = new HashMap<>();
        singleField.put("key", "value");
        
        LogEntry entry = new LogEntry(singleField, LogType.REQUEST);
        
        assertTrue(entry.hasField("key"));
        assertEquals("value", entry.getField("key"));
        assertEquals(1, entry.getFields().size());
    }

    @Test
    @DisplayName("LogEntry preserves all field types")
    void testFieldTypes() {
        Map<String, String> fields = new HashMap<>();
        fields.put("stringField", "text");
        fields.put("numericField", "123");
        fields.put("floatField", "45.67");
        fields.put("booleanField", "true");
        
        LogEntry entry = new LogEntry(fields, LogType.APM);
        
        assertEquals("text", entry.getField("stringField"));
        assertEquals("123", entry.getField("numericField"));
        assertEquals("45.67", entry.getField("floatField"));
        assertEquals("true", entry.getField("booleanField"));
    }
}

