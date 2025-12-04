package com.logaggregator;

import com.logaggregator.aggregator.*;
import com.logaggregator.model.LogEntry;
import com.logaggregator.model.LogType;
import com.logaggregator.parser.LogLineParser;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Main application class for the Log Aggregator
 */
public class LogAggregator {
    private final LogLineParser parser;
    private final APMAggregator apmAggregator;
    private final ApplicationAggregator applicationAggregator;
    private final RequestAggregator requestAggregator;
    private final Gson gson;

    public LogAggregator() {
        this.parser = new LogLineParser();
        this.apmAggregator = new APMAggregator();
        this.applicationAggregator = new ApplicationAggregator();
        this.requestAggregator = new RequestAggregator();
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    public static void main(String[] args) {
        if (args.length < 2 || !args[0].equals("--file")) {
            System.err.println("Usage: java -jar log-aggregator.jar --file <filename.txt>");
            System.exit(1);
        }

        String inputFile = args[1];

        // Validate file extension
        if (!inputFile.endsWith(".txt")) {
            System.err.println("Error: Input file must have .txt extension");
            System.exit(1);
        }

        // Validate file exists
        if (!Files.exists(Paths.get(inputFile))) {
            System.err.println("Error: File '" + inputFile + "' not found");
            System.exit(1);
        }

        LogAggregator aggregator = new LogAggregator();
        try {
            aggregator.processFile(inputFile);
        } catch (Exception e) {
            System.err.println("Error processing file: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * Process a log file and generate output JSON files
     */
    public void processFile(String inputFile) throws IOException {
        System.out.println("Reading log file: " + inputFile);

        // Parse logs and classify them
        List<LogEntry> apmLogs = new ArrayList<>();
        List<LogEntry> applicationLogs = new ArrayList<>();
        List<LogEntry> requestLogs = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
            String line;
            int lineNum = 0;
            
            while ((line = reader.readLine()) != null) {
                lineNum++;
                line = line.trim();
                
                if (line.isEmpty()) {
                    continue; // Skip empty lines
                }

                LogEntry entry = parser.parseLine(line);
                if (entry != null) {
                    switch (entry.getType()) {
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
                            // Ignore unknown types
                            break;
                    }
                }
            }
        }

        System.out.println("Parsed logs: " + apmLogs.size() + " APM, " + 
                          applicationLogs.size() + " Application, " + 
                          requestLogs.size() + " Request");

        // Aggregate logs
        JsonElement apmResult = apmAggregator.aggregate(apmLogs);
        JsonElement applicationResult = applicationAggregator.aggregate(applicationLogs);
        JsonElement requestResult = requestAggregator.aggregate(requestLogs);

        // Write output files
        writeJsonOutput("apm.json", apmResult);
        writeJsonOutput("application.json", applicationResult);
        writeJsonOutput("request.json", requestResult);

        System.out.println("✓ Successfully generated output files:");
        System.out.println("  - apm.json");
        System.out.println("  - application.json");
        System.out.println("  - request.json");
    }

    /**
     * Write JSON data to a file
     */
    private void writeJsonOutput(String filename, JsonElement data) throws IOException {
        try (FileWriter writer = new FileWriter(filename)) {
            gson.toJson(data, writer);
        }
    }

    // Getters for testing
    public LogLineParser getParser() {
        return parser;
    }

    public APMAggregator getApmAggregator() {
        return apmAggregator;
    }

    public ApplicationAggregator getApplicationAggregator() {
        return applicationAggregator;
    }

    public RequestAggregator getRequestAggregator() {
        return requestAggregator;
    }
}
