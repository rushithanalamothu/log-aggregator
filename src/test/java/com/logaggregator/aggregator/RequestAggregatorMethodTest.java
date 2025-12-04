package com.logaggregator.aggregator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit tests for RequestAggregator public methods
 * Tests calculatePercentile method with various inputs
 */
@DisplayName("Request Aggregator Method Tests")
class RequestAggregatorMethodTest {
    private RequestAggregator aggregator;

    @BeforeEach
    void setUp() {
        aggregator = new RequestAggregator();
    }

    @Test
    @DisplayName("calculatePercentile with single value returns that value")
    void testCalculatePercentileSingleValue() {
        List<Double> values = Collections.singletonList(100.0);
        
        assertEquals(100.0, aggregator.calculatePercentile(values, 50));
        assertEquals(100.0, aggregator.calculatePercentile(values, 90));
        assertEquals(100.0, aggregator.calculatePercentile(values, 95));
        assertEquals(100.0, aggregator.calculatePercentile(values, 99));
    }

    @Test
    @DisplayName("calculatePercentile with two values")
    void testCalculatePercentileTwoValues() {
        List<Double> values = Arrays.asList(10.0, 20.0);
        
        assertEquals(10.0, aggregator.calculatePercentile(values, 50));
        assertEquals(20.0, aggregator.calculatePercentile(values, 90));
    }

    @Test
    @DisplayName("calculatePercentile 50th percentile (median)")
    void testCalculatePercentile50th() {
        List<Double> values = Arrays.asList(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0, 10.0);
        double result = aggregator.calculatePercentile(values, 50);
        
        assertEquals(5.0, result);
    }

    @Test
    @DisplayName("calculatePercentile 90th percentile")
    void testCalculatePercentile90th() {
        List<Double> values = Arrays.asList(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0, 10.0);
        double result = aggregator.calculatePercentile(values, 90);
        
        assertEquals(9.0, result);
    }

    @Test
    @DisplayName("calculatePercentile 95th percentile")
    void testCalculatePercentile95th() {
        List<Double> values = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            values.add((double) i);
        }
        double result = aggregator.calculatePercentile(values, 95);
        
        assertEquals(95.0, result);
    }

    @Test
    @DisplayName("calculatePercentile 99th percentile")
    void testCalculatePercentile99th() {
        List<Double> values = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            values.add((double) i);
        }
        double result = aggregator.calculatePercentile(values, 99);
        
        assertEquals(99.0, result);
    }

    @Test
    @DisplayName("calculatePercentile with floating point values")
    void testCalculatePercentileFloatingPoint() {
        List<Double> values = Arrays.asList(1.5, 2.7, 3.9, 4.2, 5.8, 6.1, 7.3, 8.5, 9.2, 10.6);
        double result = aggregator.calculatePercentile(values, 50);
        
        assertTrue(result >= 5.0 && result <= 7.0);
    }

    @Test
    @DisplayName("calculatePercentile with unsorted list")
    void testCalculatePercentileUnsorted() {
        // List should be sorted before calling calculatePercentile
        List<Double> values = Arrays.asList(50.0, 10.0, 30.0, 20.0, 40.0);
        Collections.sort(values);
        
        double result = aggregator.calculatePercentile(values, 50);
        assertEquals(30.0, result);
    }

    @Test
    @DisplayName("calculatePercentile with duplicate values")
    void testCalculatePercentileDuplicates() {
        List<Double> values = Arrays.asList(5.0, 5.0, 10.0, 10.0, 15.0, 15.0, 20.0, 20.0);
        double result = aggregator.calculatePercentile(values, 50);
        
        assertTrue(result >= 10.0 && result <= 15.0);
    }

    @Test
    @DisplayName("calculatePercentile with large dataset")
    void testCalculatePercentileLargeDataset() {
        List<Double> values = new ArrayList<>();
        for (int i = 1; i <= 1000; i++) {
            values.add((double) i);
        }
        
        assertEquals(500.0, aggregator.calculatePercentile(values, 50));
        assertEquals(900.0, aggregator.calculatePercentile(values, 90));
        assertEquals(950.0, aggregator.calculatePercentile(values, 95));
        assertEquals(990.0, aggregator.calculatePercentile(values, 99));
    }

    @Test
    @DisplayName("calculatePercentile with zero percentile")
    void testCalculatePercentileZero() {
        List<Double> values = Arrays.asList(10.0, 20.0, 30.0, 40.0, 50.0);
        double result = aggregator.calculatePercentile(values, 0);
        
        // Should return first element or close to it
        assertTrue(result <= 10.0);
    }

    @Test
    @DisplayName("calculatePercentile with 100 percentile")
    void testCalculatePercentile100() {
        List<Double> values = Arrays.asList(10.0, 20.0, 30.0, 40.0, 50.0);
        double result = aggregator.calculatePercentile(values, 100);
        
        // Should return last element
        assertEquals(50.0, result);
    }

    @Test
    @DisplayName("calculatePercentile with negative values")
    void testCalculatePercentileNegativeValues() {
        List<Double> values = Arrays.asList(-50.0, -30.0, -10.0, 10.0, 30.0, 50.0);
        double result = aggregator.calculatePercentile(values, 50);
        
        assertTrue(result >= -10.0 && result <= 10.0);
    }

    @Test
    @DisplayName("calculatePercentile with very small values")
    void testCalculatePercentileSmallValues() {
        List<Double> values = Arrays.asList(0.001, 0.002, 0.003, 0.004, 0.005);
        double result = aggregator.calculatePercentile(values, 50);
        
        assertEquals(0.003, result, 0.0001);
    }

    @Test
    @DisplayName("calculatePercentile with empty list returns 0")
    void testCalculatePercentileEmptyList() {
        List<Double> values = new ArrayList<>();
        double result = aggregator.calculatePercentile(values, 50);
        
        assertEquals(0.0, result);
    }

    @Test
    @DisplayName("calculatePercentile with three values at different percentiles")
    void testCalculatePercentileThreeValues() {
        List<Double> values = Arrays.asList(100.0, 200.0, 300.0);
        
        // Test various percentiles
        assertTrue(aggregator.calculatePercentile(values, 33) >= 100.0);
        assertTrue(aggregator.calculatePercentile(values, 50) >= 100.0);
        assertTrue(aggregator.calculatePercentile(values, 67) >= 200.0);
        assertTrue(aggregator.calculatePercentile(values, 99) >= 200.0);
    }
}

