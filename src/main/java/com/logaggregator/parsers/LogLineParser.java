package com.logaggregator.parsers;

import com.logaggregator.models.LogEntry;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parser for log lines in key=value format
 */
public class LogLineParser {
    // Pattern to match key=value pairs, handling quoted values
    private static final Pattern KEY_VALUE_PATTERN = Pattern.compile("(\\w+)=(\"(?:[^\"\\\\]|\\\\.)*\"|[^\\s]+)");
    
    /**
     * Parse a log line into a LogEntry
     * @param line The log line to parse
     * @return LogEntry containing parsed key-value pairs, or null if parsing fails
     */
    public LogEntry parseLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }
        
        LogEntry entry = new LogEntry();
        Matcher matcher = KEY_VALUE_PATTERN.matcher(line);
        
        int matchCount = 0;
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = matcher.group(2);
            
            // Remove quotes if present
            if (value.startsWith("\"") && value.endsWith("\"")) {
                value = value.substring(1, value.length() - 1);
            }
            
            // Try to parse as number
            Object parsedValue = parseValue(value);
            entry.put(key, parsedValue);
            matchCount++;
        }
        
        // Return null if no key-value pairs were found
        return matchCount > 0 ? entry : null;
    }
    
    /**
     * Parse a string value to appropriate type (Integer, Double, or String)
     */
    private Object parseValue(String value) {
        // Try integer
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            // Not an integer
        }
        
        // Try double
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            // Not a double
        }
        
        // Keep as string
        return value;
    }
}

