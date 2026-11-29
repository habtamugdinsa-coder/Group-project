package com.studentpm.storage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class FileStorage {

    private final Path dataFolder = Paths.get("data");

    // Save records to a file
    public void saveRecords(String fileName, List<String> records) {

        try {

            // Create the data folder if it doesn't exist
            Files.createDirectories(dataFolder);

            Path filePath = dataFolder.resolve(fileName);

            BufferedWriter writer = Files.newBufferedWriter(
                    filePath, StandardCharsets.UTF_8);

            for (String record : records) {
                writer.write(record);
                writer.newLine();
            }

            writer.close();

            System.out.println(fileName + " saved successfully.");

        } catch (IOException e) {

            System.out.println("Error saving " + fileName);
            System.out.println(e.getMessage());
        }
    }

    // Load records from a file
    public List<String> loadRecords(String fileName) {

        List<String> records = new ArrayList<>();

        Path filePath = dataFolder.resolve(fileName);

        // Check if the file exists
        if (!Files.exists(filePath)) {
            System.out.println(fileName + " does not exist yet.");
            return records;
        }

        try {

            BufferedReader reader = Files.newBufferedReader(
                    filePath, StandardCharsets.UTF_8);

            String line;

            while ((line = reader.readLine()) != null) {
                records.add(line);
            }

            reader.close();

            System.out.println(fileName + " loaded successfully.");

        } catch (IOException e) {

            System.out.println("Error loading " + fileName);
            System.out.println(e.getMessage());
        }

        return records;
    }

    // Save project records
    public void saveProjects(List<String> projects) {
        saveRecords("projects.txt", projects);
    }

    // Load project records
    public List<String> loadProjects() {
        return loadRecords("projects.txt");
    }

    // Save team records
    public void saveTeams(List<String> teams) {
        saveRecords("teams.txt", teams);
    }

    // Load team records
    public List<String> loadTeams() {
        return loadRecords("teams.txt");
    }
}