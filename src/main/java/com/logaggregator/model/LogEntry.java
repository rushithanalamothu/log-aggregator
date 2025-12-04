package com.logaggregator.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a parsed log entry with key-value pairs
 */
public class LogEntry {
    private final Map<String, String> fields;
    private final LogType type;

    public LogEntry(Map<String, String> fields, LogType type) {
        this.fields = new HashMap<>(fields);
        this.type = type;
    }

    public Map<String, String> getFields() {
        return new HashMap<>(fields);
    }

    public String getField(String key) {
        return fields.get(key);
    }

    public LogType getType() {
        return type;
    }

    public boolean hasField(String key) {
        return fields.containsKey(key);
    }

    public String getFieldOrDefault(String key, String defaultValue) {
        return fields.getOrDefault(key, defaultValue);
    }

    @Override
    public String toString() {
        return "LogEntry{type=" + type + ", fields=" + fields + "}";
    }
}
