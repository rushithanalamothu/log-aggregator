package com.logaggregator.models;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a parsed log entry with key-value pairs
 */
public class LogEntry {
    private final Map<String, Object> fields;
    private LogType type;

    public LogEntry() {
        this.fields = new HashMap<>();
        this.type = LogType.UNKNOWN;
    }

    public void put(String key, Object value) {
        fields.put(key, value);
    }

    public Object get(String key) {
        return fields.get(key);
    }

    public String getString(String key) {
        Object value = fields.get(key);
        return value != null ? value.toString() : null;
    }

    public Integer getInt(String key) {
        Object value = fields.get(key);
        if (value instanceof Integer) {
            return (Integer) value;
        } else if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    public Double getDouble(String key) {
        Object value = fields.get(key);
        if (value instanceof Double) {
            return (Double) value;
        } else if (value instanceof Integer) {
            return ((Integer) value).doubleValue();
        } else if (value instanceof String) {
            try {
                return Double.parseDouble((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    public boolean containsKey(String key) {
        return fields.containsKey(key);
    }

    public boolean containsAllKeys(String... keys) {
        for (String key : keys) {
            if (!fields.containsKey(key)) {
                return false;
            }
        }
        return true;
    }

    public LogType getType() {
        return type;
    }

    public void setType(LogType type) {
        this.type = type;
    }

    public Map<String, Object> getFields() {
        return new HashMap<>(fields);
    }

    @Override
    public String toString() {
        return "LogEntry{type=" + type + ", fields=" + fields + "}";
    }
}
