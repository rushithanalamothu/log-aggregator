package com.logaggregator.parsers;

import com.logaggregator.models.LogEntry;
import com.logaggregator.models.LogType;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parser that classifies log entries into APM, Application, and Request logs
 */
public class LogParser {
    
    // Pattern to match key=value pairs, handling quoted values
    private static final Pattern KEY_VALUE_PATTERN = Pattern.compile("(\\w+)=(\"(?:[^\"\\\\]|\\\\.)*\"|[^\\s]+)");
    
    private final List<LogEntry> apmLogs = new ArrayList<>();
    private final List<LogEntry> applicationLogs = new ArrayList<>();
    private final List<LogEntry> requestLogs = new ArrayList<>();
    private final List<String> invalidLogs = new ArrayList<>();

    /**
     * Parse a single log line and classify it
     */
    public void parseLine(String line, int lineNumber) {
        try {
            LogEntry entry = parseKeyValuePairs(line);
            
            if (entry == null || entry.getFields().isEmpty()) {
                invalidLogs.add("Line " + lineNumber + ": " + line);
                return;
            }

            // Classify the log entry
            LogType type = classifyLog(entry);
            entry.setType(type);

            switch (type) {
                case APM:
                    apmLogs.add(entry);
                    break;
                case APPLICATION:
                    applicationLogs.add(entry);
                    break;
                case REQUEST:
                    requestLogs.add(entry);
                    break;
                default:
                    invalidLogs.add("Line " + lineNumber + ": " + line);
                    break;
            }
        } catch (Exception e) {
            invalidLogs.add("Line " + lineNumber + ": " + line);
        }
    }

    /**
     * Parse key=value pairs from a log line
     */
    public LogEntry parseKeyValuePairs(String line) {
        LogEntry entry = new LogEntry();
        Matcher matcher = KEY_VALUE_PATTERN.matcher(line);

        while (matcher.find()) {
            String key = matcher.group(1);
            String value = matcher.group(2);

            // Remove quotes if present
            if (value.startsWith("\"") && value.endsWith("\"")) {
                value = value.substring(1, value.length() - 1);
            }

            // Try to convert to appropriate type
            Object typedValue = parseValue(value);
            entry.put(key, typedValue);
        }

        return entry;
    }

    /**
     * Parse a string value to appropriate type (Integer, Double, or String)
     */
    private Object parseValue(String value) {
        // Try Integer
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            // Not an integer
        }

        // Try Double
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            // Not a double
        }

        // Return as String
        return value;
    }

    /**
     * Classify a log entry based on its keys
     */
    private LogType classifyLog(LogEntry entry) {
        // APM logs have 'metric' and 'value' keys
        if (entry.containsAllKeys("metric", "value")) {
            return LogType.APM;
        }

        // Application logs have 'level' key
        if (entry.containsKey("level")) {
            return LogType.APPLICATION;
        }

        // Request logs have request_method, request_url, response_status, response_time_ms
        if (entry.containsAllKeys("request_method", "request_url", "response_status", "response_time_ms")) {
            return LogType.REQUEST;
        }

        return LogType.UNKNOWN;
    }

    public List<LogEntry> getApmLogs() {
        return apmLogs;
    }

    public List<LogEntry> getApplicationLogs() {
        return applicationLogs;
    }

    public List<LogEntry> getRequestLogs() {
        return requestLogs;
    }

    public List<String> getInvalidLogs() {
        return invalidLogs;
    }
}

