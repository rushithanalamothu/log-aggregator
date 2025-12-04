package com.logaggregator.aggregator;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit tests for APMAggregator public methods
 * Tests calculateStatistics method with various inputs
 */
@DisplayName("APM Aggregator Method Tests")
class APMAggregatorMethodTest {
    private APMAggregator aggregator;

    @BeforeEach
    void setUp() {
        aggregator = new APMAggregator();
    }

    @Test
    @DisplayName("calculateStatistics with single value")
    void testCalculateStatisticsSingleValue() {
        List<Double> values = Collections.singletonList(50.0);
        JsonObject result = aggregator.calculateStatistics(values);

        assertNotNull(result);
        assertEquals(50.0, result.get("minimum").getAsDouble());
        assertEquals(50.0, result.get("median").getAsDouble());
        assertEquals(50.0, result.get("average").getAsDouble());
        assertEquals(50.0, result.get("max").getAsDouble());
    }

    @Test
    @DisplayName("calculateStatistics with two values")
    void testCalculateStatisticsTwoValues() {
        List<Double> values = Arrays.asList(10.0, 20.0);
        JsonObject result = aggregator.calculateStatistics(values);

        assertEquals(10.0, result.get("minimum").getAsDouble());
        assertEquals(15.0, result.get("median").getAsDouble());  // Average of 10 and 20
        assertEquals(15.0, result.get("average").getAsDouble());
        assertEquals(20.0, result.get("max").getAsDouble());
    }

    @Test
    @DisplayName("calculateStatistics with odd number of values")
    void testCalculateStatisticsOddCount() {
        List<Double> values = Arrays.asList(1.0, 2.0, 3.0, 4.0, 5.0);
        JsonObject result = aggregator.calculateStatistics(values);

        assertEquals(1.0, result.get("minimum").getAsDouble());
        assertEquals(3.0, result.get("median").getAsDouble());
        assertEquals(3.0, result.get("average").getAsDouble());
        assertEquals(5.0, result.get("max").getAsDouble());
    }

    @Test
    @DisplayName("calculateStatistics with even number of values")
    void testCalculateStatisticsEvenCount() {
        List<Double> values = Arrays.asList(10.0, 20.0, 30.0, 40.0);
        JsonObject result = aggregator.calculateStatistics(values);

        assertEquals(10.0, result.get("minimum").getAsDouble());
        assertEquals(25.0, result.get("median").getAsDouble());  // (20+30)/2
        assertEquals(25.0, result.get("average").getAsDouble());  // (10+20+30+40)/4
        assertEquals(40.0, result.get("max").getAsDouble());
    }

    @Test
    @DisplayName("calculateStatistics with floating point values")
    void testCalculateStatisticsFloatingPoint() {
        List<Double> values = Arrays.asList(1.5, 2.7, 3.9, 4.2);
        JsonObject result = aggregator.calculateStatistics(values);

        assertEquals(1.5, result.get("minimum").getAsDouble(), 0.001);
        // Average = (1.5 + 2.7 + 3.9 + 4.2) / 4 = 12.3 / 4 = 3.075
        assertEquals(3.075, result.get("average").getAsDouble(), 0.001);
        assertEquals(4.2, result.get("max").getAsDouble(), 0.001);
    }

    @Test
    @DisplayName("calculateStatistics with negative values")
    void testCalculateStatisticsNegativeValues() {
        List<Double> values = Arrays.asList(-10.0, -5.0, 0.0, 5.0, 10.0);
        JsonObject result = aggregator.calculateStatistics(values);

        assertEquals(-10.0, result.get("minimum").getAsDouble());
        assertEquals(0.0, result.get("median").getAsDouble());
        assertEquals(0.0, result.get("average").getAsDouble());
        assertEquals(10.0, result.get("max").getAsDouble());
    }

    @Test
    @DisplayName("calculateStatistics with zero values")
    void testCalculateStatisticsZeroValues() {
        List<Double> values = Arrays.asList(0.0, 0.0, 0.0);
        JsonObject result = aggregator.calculateStatistics(values);

        assertEquals(0.0, result.get("minimum").getAsDouble());
        assertEquals(0.0, result.get("median").getAsDouble());
        assertEquals(0.0, result.get("average").getAsDouble());
        assertEquals(0.0, result.get("max").getAsDouble());
    }

    @Test
    @DisplayName("calculateStatistics with large values")
    void testCalculateStatisticsLargeValues() {
        List<Double> values = Arrays.asList(1000000.0, 2000000.0, 3000000.0);
        JsonObject result = aggregator.calculateStatistics(values);

        assertEquals(1000000.0, result.get("minimum").getAsDouble());
        assertEquals(2000000.0, result.get("median").getAsDouble());
        assertEquals(2000000.0, result.get("average").getAsDouble());
        assertEquals(3000000.0, result.get("max").getAsDouble());
    }

    @Test
    @DisplayName("calculateStatistics with very small values")
    void testCalculateStatisticsSmallValues() {
        List<Double> values = Arrays.asList(0.001, 0.002, 0.003);
        JsonObject result = aggregator.calculateStatistics(values);

        assertEquals(0.001, result.get("minimum").getAsDouble(), 0.0001);
        assertEquals(0.002, result.get("median").getAsDouble(), 0.0001);
        assertEquals(0.002, result.get("average").getAsDouble(), 0.0001);
        assertEquals(0.003, result.get("max").getAsDouble(), 0.0001);
    }

    @Test
    @DisplayName("calculateStatistics with empty list returns empty object")
    void testCalculateStatisticsEmpty() {
        List<Double> values = new ArrayList<>();
        JsonObject result = aggregator.calculateStatistics(values);

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    @DisplayName("calculateStatistics with hundred values")
    void testCalculateStatisticsHundredValues() {
        List<Double> values = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            values.add((double) i);
        }
        JsonObject result = aggregator.calculateStatistics(values);

        assertEquals(1.0, result.get("minimum").getAsDouble());
        assertEquals(50.5, result.get("median").getAsDouble());
        assertEquals(50.5, result.get("average").getAsDouble());
        assertEquals(100.0, result.get("max").getAsDouble());
    }

    @Test
    @DisplayName("calculateStatistics result contains all required fields")
    void testCalculateStatisticsContainsAllFields() {
        List<Double> values = Arrays.asList(1.0, 2.0, 3.0);
        JsonObject result = aggregator.calculateStatistics(values);

        assertTrue(result.has("minimum"));
        assertTrue(result.has("median"));
        assertTrue(result.has("average"));
        assertTrue(result.has("max"));
        assertEquals(4, result.size());
    }
}

