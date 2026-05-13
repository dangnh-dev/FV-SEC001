package com.flinters;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public class CsvProcessor {
    private static final Logger logger = Logger.getLogger(CsvProcessor.class.getName());
    private static final String[] EXPECTED_HEADERS = {"campaign_id", "date", "impressions", "clicks", "spend", "conversions"};

    public Map<String, CampaignStats> processCsv(String inputPath) throws IOException {
        Map<String, CampaignStats> stats = new HashMap<>();
        long lineCount = 0;
        long errorCount = 0;

        Path path = Paths.get(inputPath);
        if (!Files.exists(path)) {
            throw new FileNotFoundException("Input file not found: " + inputPath);
        }

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new IOException("Empty file");
            }
            validateHeader(headerLine);

            String line;
            while ((line = reader.readLine()) != null) {
                lineCount++;
                try {
                    processLine(line, stats);
                } catch (Exception e) {
                    errorCount++;
                    logger.warning("Skipped invalid line " + lineCount + ": " + e.getMessage());
                }
            }
        }

        logger.info("Processed " + lineCount + " lines, " + errorCount + " errors");
        return stats;
    }

    private void validateHeader(String header) {
        String[] headers = header.toLowerCase().split(",");
        for (int i = 0; i < EXPECTED_HEADERS.length && i < headers.length; i++) {
            if (!headers[i].trim().equals(EXPECTED_HEADERS[i])) {
                throw new IllegalArgumentException("Invalid header at column " + (i+1) +
                        ": expected '" + EXPECTED_HEADERS[i] + "', got '" + headers[i].trim() + "'");
            }
        }
    }

    private void processLine(String line, Map<String, CampaignStats> stats) {
        String[] fields = line.split(",", -1); // -1 to keep empty fields at the end
        if (fields.length < 6) {
            throw new IllegalArgumentException("Too few columns: " + fields.length);
        }

        String campaignId = fields[0].trim();
        long impressions = parseLong(fields[2].trim());
        long clicks = parseLong(fields[3].trim());
        double spend = parseDouble(fields[4].trim());
        long conversions = parseLong(fields[5].trim());

        stats.computeIfAbsent(campaignId, CampaignStats::new).aggregate(impressions, clicks, spend, conversions);
    }

    private long parseLong(String s) {
        if (s.isEmpty()) return 0;
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid long: '" + s + "'");
        }
    }

    private double parseDouble(String s) {
        if (s.isEmpty()) return 0.0;
        try {
            return Double.parseDouble(s.replace(",", ""));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid double: '" + s + "'");
        }
    }
}