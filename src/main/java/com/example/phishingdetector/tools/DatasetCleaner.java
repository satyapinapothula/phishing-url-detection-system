package com.example.phishingdetector.tools;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * One-off data preparation tool. Not part of the Spring application context -
 * run manually, once, to turn the raw Kaggle CSV into a clean, balanced
 * dataset/urls_clean.csv used for model training in Phase 7.
 */
public class DatasetCleaner {

    private static final String INPUT_PATH = "dataset/malicious_phish.csv";
    private static final String OUTPUT_PATH = "dataset/urls_clean.csv";

    // Cap per class so training stays fast on a student laptop while still
    // being a meaningfully large, real dataset.
    private static final int MAX_PER_CLASS = 20000;

    public static void main(String[] args) throws IOException {
        Set<String> benignUrls = new LinkedHashSet<>();
        Set<String> phishingUrls = new LinkedHashSet<>();

        int totalLines = 0;
        int skippedMalformed = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(INPUT_PATH))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                totalLines++;

                int lastComma = line.lastIndexOf(',');
                if (lastComma < 0) {
                    skippedMalformed++;
                    continue;
                }

                String url = line.substring(0, lastComma).trim();
                String label = line.substring(lastComma + 1).trim();

                if (!isCleanText(url) || url.isEmpty() || url.length() > 2048) {
                    skippedMalformed++;
                    continue;
                }

                if (label.equals("benign")) {
                    benignUrls.add(url);
                } else if (label.equals("phishing")) {
                    phishingUrls.add(url);
                }
                // defacement / malware / anything else: intentionally dropped -
                // out of scope for this binary SAFE/PHISHING classifier.
            }
        }

        System.out.println("Total raw data lines read: " + totalLines);
        System.out.println("Skipped malformed/binary lines: " + skippedMalformed);
        System.out.println("Unique benign URLs: " + benignUrls.size());
        System.out.println("Unique phishing URLs: " + phishingUrls.size());

        List<String> benignList = new ArrayList<>(benignUrls);
        List<String> phishingList = new ArrayList<>(phishingUrls);
        Collections.shuffle(benignList, new java.util.Random(42));
        Collections.shuffle(phishingList, new java.util.Random(42));

        int perClass = Math.min(MAX_PER_CLASS, Math.min(benignList.size(), phishingList.size()));
        System.out.println("Balancing to " + perClass + " URLs per class.");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(OUTPUT_PATH))) {
            writer.write("url,label");
            writer.newLine();

            for (int i = 0; i < perClass; i++) {
                writer.write(csvEscape(benignList.get(i)) + ",SAFE");
                writer.newLine();
            }
            for (int i = 0; i < perClass; i++) {
                writer.write(csvEscape(phishingList.get(i)) + ",PHISHING");
                writer.newLine();
            }
        }

        System.out.println("Wrote " + (perClass * 2) + " rows to " + OUTPUT_PATH);
    }

    // Rejects lines containing control characters / non-printable garbage,
    // which is how we filter out the corrupted binary rows seen in the raw file.
    private static boolean isCleanText(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 0x20 || c == 0x7F) {
                return false;
            }
        }
        return true;
    }

    // If a URL contains a comma, quote it per basic CSV convention so the
    // output file itself stays properly parseable (unlike the source file).
    private static String csvEscape(String value) {
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}