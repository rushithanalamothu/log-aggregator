package com.logaggregator.writer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileWriter;
import java.io.IOException;

/**
 * Writer for outputting aggregated data to JSON files
 */
public class JsonWriter {
    private final Gson gson;

    public JsonWriter() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
    }

    /**
     * Write data to a JSON file
     * 
     * @param filename The output filename
     * @param data The data to write
     * @throws IOException if writing fails
     */
    public void writeToFile(String filename, Object data) throws IOException {
        try (FileWriter writer = new FileWriter(filename)) {
            gson.toJson(data, writer);
        }
    }
}

