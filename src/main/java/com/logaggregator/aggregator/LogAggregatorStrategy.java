package com.logaggregator.aggregator;

import com.logaggregator.model.LogEntry;
import com.google.gson.JsonElement;

import java.util.List;

/**
 * Interface for log aggregation strategies
 */
public interface LogAggregatorStrategy {
    /**
     * Aggregate a list of log entries
     * 
     * @param logs List of log entries to aggregate
     * @return JSON element representing the aggregated data
     */
    JsonElement aggregate(List<LogEntry> logs);
}

