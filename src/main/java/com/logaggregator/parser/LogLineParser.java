package com.logaggregator.parser;

import com.logaggregator.model.LogEntry;
import com.logaggregator.model.LogType;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parser for log lines in key=value format
 */
public class LogLineParser {
    // Pattern to match key=value pairs, handling quoted values
    private static final Pattern KEY_VALUE_PATTERN = Pattern.compile("(\\w+)=(\"(?:[^\"\\\\]|\\\\.)*\"|[^\\s]+)");

    /**
     * Parse a single log line into a LogEntry
     * 
     * @param line The log line to parse
     * @return LogEntry if parsing succeeds, null if line is corrupted
     */
    public LogEntry parseLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }

        Map<String, String> fields = parseKeyValuePairs(line);
        
        if (fields.isEmpty()) {
            return null; // Corrupted line
        }

        LogType type = classifyLog(fields);
        
        if (type == LogType.UNKNOWN) {
            return null; // Can't classify, treat as corrupted
        }

        return new LogEntry(fields, type);
    }

    /**
     * Parse key=value pairs from a log line
     * 
     * @param line The log line
     * @return Map of key-value pairs
     */
    public Map<String, String> parseKeyValuePairs(String line) {
        Map<String, String> fields = new HashMap<>();
        Matcher matcher = KEY_VALUE_PATTERN.matcher(line);

        while (matcher.find()) {
            String key = matcher.group(1);
            String value = matcher.group(2);

            // Remove quotes if present
            if (value.startsWith("\"") && value.endsWith("\"")) {
                value = value.substring(1, value.length() - 1);
            }

            fields.put(key, value);
        }

        return fields;
    }

    /**
     * Classify a log entry based on its fields
     * 
     * @param fields The fields map
     * @return The LogType
     */
    public LogType classifyLog(Map<String, String> fields) {
        // APM logs have 'metric' and 'value' keys
        if (fields.containsKey("metric") && fields.containsKey("value")) {
            return LogType.APM;
        }

        // Application logs have 'level' key
        if (fields.containsKey("level")) {
            return LogType.APPLICATION;
        }

        // Request logs have request_method, request_url, response_status, response_time_ms
        if (fields.containsKey("request_method") && 
            fields.containsKey("request_url") && 
            fields.containsKey("response_status") && 
            fields.containsKey("response_time_ms")) {
            return LogType.REQUEST;
        }

        return LogType.UNKNOWN;
    }
}
