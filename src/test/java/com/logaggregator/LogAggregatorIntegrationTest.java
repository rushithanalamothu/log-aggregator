package com.logaggregator;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.*;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the Log Aggregator
 * Tests the complete workflow from file input to JSON output
 */
@DisplayName("Log Aggregator Integration Tests")
class LogAggregatorIntegrationTest {
    private static final String TEST_INPUT_FILE = "test_logs.txt";
    private static final String APM_OUTPUT = "apm.json";
    private static final String APP_OUTPUT = "application.json";
    private static final String REQ_OUTPUT = "request.json";

    private LogAggregator aggregator;
    private Gson gson;

    @BeforeEach
    void setUp() {
        aggregator = new LogAggregator();
        gson = new Gson();
    }

    @AfterEach
    void cleanup() {
        // Clean up output files
        deleteFileIfExists(APM_OUTPUT);
        deleteFileIfExists(APP_OUTPUT);
        deleteFileIfExists(REQ_OUTPUT);
        deleteFileIfExists(TEST_INPUT_FILE);
    }

    @Test
    @DisplayName("Process complete log file and generate correct outputs")
    void testCompleteWorkflow() throws IOException {
        // Create test log file
        String testLogs = 
            "timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72\n" +
            "timestamp=2024-02-24T16:22:20Z level=INFO message=\"Scheduled maintenance starting\" host=webserver1\n" +
            "timestamp=2024-02-24T16:22:25Z request_method=POST request_url=\"/api/update\" response_status=202 response_time_ms=200 host=webserver1\n" +
            "timestamp=2024-02-24T16:22:30Z metric=memory_usage_percent host=webserver1 value=85\n" +
            "timestamp=2024-02-24T16:22:35Z level=ERROR message=\"Update process failed\" error_code=5012 host=webserver1\n" +
            "timestamp=2024-02-24T16:22:40Z request_method=GET request_url=\"/api/status\" response_status=200 response_time_ms=100 host=webserver1\n";

        writeTestFile(TEST_INPUT_FILE, testLogs);

        // Process the file
        aggregator.processFile(TEST_INPUT_FILE);

        // Verify all output files were created
        assertTrue(Files.exists(Paths.get(APM_OUTPUT)), "APM output file should exist");
        assertTrue(Files.exists(Paths.get(APP_OUTPUT)), "Application output file should exist");
        assertTrue(Files.exists(Paths.get(REQ_OUTPUT)), "Request output file should exist");

        // Verify APM output
        JsonObject apmData = readJsonFile(APM_OUTPUT);
        assertTrue(apmData.has("cpu_usage_percent"));
        assertTrue(apmData.has("memory_usage_percent"));
        
        JsonObject cpuStats = apmData.getAsJsonObject("cpu_usage_percent");
        assertEquals(72.0, cpuStats.get("minimum").getAsDouble());
        assertEquals(72.0, cpuStats.get("max").getAsDouble());

        // Verify Application output
        JsonObject appData = readJsonFile(APP_OUTPUT);
        assertEquals(2, appData.size()); // ERROR and INFO
        assertEquals(1, appData.get("ERROR").getAsInt());
        assertEquals(1, appData.get("INFO").getAsInt());

        // Verify Request output
        JsonObject reqData = readJsonFile(REQ_OUTPUT);
        assertTrue(reqData.has("/api/update"));
        assertTrue(reqData.has("/api/status"));
    }

    @Test
    @DisplayName("Handle empty log file")
    void testEmptyLogFile() throws IOException {
        writeTestFile(TEST_INPUT_FILE, "");

        aggregator.processFile(TEST_INPUT_FILE);

        // All files should be created but empty
        JsonObject apmData = readJsonFile(APM_OUTPUT);
        JsonObject appData = readJsonFile(APP_OUTPUT);
        JsonObject reqData = readJsonFile(REQ_OUTPUT);

        assertEquals(0, apmData.size());
        assertEquals(0, appData.size());
        assertEquals(0, reqData.size());
    }

    @Test
    @DisplayName("Handle file with corrupted lines")
    void testCorruptedLines() throws IOException {
        String testLogs = 
            "this is a corrupted log line\n" +
            "timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=72\n" +
            "another corrupted line here\n" +
            "timestamp=2024-02-24T16:22:20Z level=INFO message=\"Valid log\" host=webserver1\n";

        writeTestFile(TEST_INPUT_FILE, testLogs);

        aggregator.processFile(TEST_INPUT_FILE);

        // Should only process valid lines
        JsonObject apmData = readJsonFile(APM_OUTPUT);
        JsonObject appData = readJsonFile(APP_OUTPUT);

        assertEquals(1, apmData.size());
        assertEquals(1, appData.size());
    }

    @Test
    @DisplayName("Handle file with only one log type")
    void testSingleLogType() throws IOException {
        String testLogs = 
            "timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent host=webserver1 value=60\n" +
            "timestamp=2024-02-24T16:22:20Z metric=cpu_usage_percent host=webserver1 value=70\n" +
            "timestamp=2024-02-24T16:22:25Z metric=cpu_usage_percent host=webserver1 value=80\n";

        writeTestFile(TEST_INPUT_FILE, testLogs);

        aggregator.processFile(TEST_INPUT_FILE);

        JsonObject apmData = readJsonFile(APM_OUTPUT);
        JsonObject appData = readJsonFile(APP_OUTPUT);
        JsonObject reqData = readJsonFile(REQ_OUTPUT);

        // Only APM should have data
        assertTrue(apmData.size() > 0);
        assertEquals(0, appData.size());
        assertEquals(0, reqData.size());
    }

    @Test
    @DisplayName("Calculate statistics correctly across multiple entries")
    void testStatisticsCalculation() throws IOException {
        String testLogs = 
            "timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent value=60\n" +
            "timestamp=2024-02-24T16:22:20Z metric=cpu_usage_percent value=70\n" +
            "timestamp=2024-02-24T16:22:25Z metric=cpu_usage_percent value=80\n" +
            "timestamp=2024-02-24T16:22:30Z metric=cpu_usage_percent value=90\n";

        writeTestFile(TEST_INPUT_FILE, testLogs);

        aggregator.processFile(TEST_INPUT_FILE);

        JsonObject apmData = readJsonFile(APM_OUTPUT);
        JsonObject cpuStats = apmData.getAsJsonObject("cpu_usage_percent");

        assertEquals(60.0, cpuStats.get("minimum").getAsDouble());
        assertEquals(75.0, cpuStats.get("median").getAsDouble()); // (70+80)/2
        assertEquals(75.0, cpuStats.get("average").getAsDouble()); // (60+70+80+90)/4
        assertEquals(90.0, cpuStats.get("max").getAsDouble());
    }

    @Test
    @DisplayName("Aggregate multiple routes correctly")
    void testMultipleRoutes() throws IOException {
        String testLogs = 
            "request_method=GET request_url=\"/api/status\" response_status=200 response_time_ms=100\n" +
            "request_method=GET request_url=\"/api/status\" response_status=200 response_time_ms=150\n" +
            "request_method=POST request_url=\"/api/update\" response_status=202 response_time_ms=200\n" +
            "request_method=GET request_url=\"/home\" response_status=404 response_time_ms=50\n";

        writeTestFile(TEST_INPUT_FILE, testLogs);

        aggregator.processFile(TEST_INPUT_FILE);

        JsonObject reqData = readJsonFile(REQ_OUTPUT);

        assertEquals(3, reqData.size()); // Three different routes
        assertTrue(reqData.has("/api/status"));
        assertTrue(reqData.has("/api/update"));
        assertTrue(reqData.has("/home"));

        // Check /api/status has correct stats
        JsonObject statusRoute = reqData.getAsJsonObject("/api/status");
        JsonObject responseTimes = statusRoute.getAsJsonObject("response_times");
        assertEquals(100.0, responseTimes.get("min").getAsDouble());
        assertEquals(150.0, responseTimes.get("max").getAsDouble());

        JsonObject statusCodes = statusRoute.getAsJsonObject("status_codes");
        assertEquals(2, statusCodes.get("2XX").getAsInt());
    }

    @Test
    @DisplayName("Handle mixed log types in single file")
    void testMixedLogTypes() throws IOException {
        String testLogs = 
            "timestamp=2024-02-24T16:22:15Z metric=cpu_usage_percent value=72\n" +
            "timestamp=2024-02-24T16:22:20Z level=ERROR message=\"Error occurred\"\n" +
            "request_method=GET request_url=\"/api/test\" response_status=200 response_time_ms=100\n" +
            "timestamp=2024-02-24T16:22:25Z metric=memory_usage_percent value=85\n" +
            "timestamp=2024-02-24T16:22:30Z level=INFO message=\"Info message\"\n" +
            "request_method=POST request_url=\"/api/test\" response_status=201 response_time_ms=150\n";

        writeTestFile(TEST_INPUT_FILE, testLogs);

        aggregator.processFile(TEST_INPUT_FILE);

        JsonObject apmData = readJsonFile(APM_OUTPUT);
        JsonObject appData = readJsonFile(APP_OUTPUT);
        JsonObject reqData = readJsonFile(REQ_OUTPUT);

        // Verify each type has correct count
        assertEquals(2, apmData.size()); // cpu and memory
        assertEquals(2, appData.size()); // ERROR and INFO
        assertEquals(1, reqData.size()); // /api/test route
    }

    // Helper methods

    private void writeTestFile(String filename, String content) throws IOException {
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write(content);
        }
    }

    private JsonObject readJsonFile(String filename) throws IOException {
        try (FileReader reader = new FileReader(filename)) {
            return gson.fromJson(reader, JsonObject.class);
        }
    }

    private void deleteFileIfExists(String filename) {
        try {
            Files.deleteIfExists(Paths.get(filename));
        } catch (IOException e) {
            // Ignore
        }
    }
}

