package edu.course.lab05;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class TaskFileLoader {
    private static final String EXPECTED_HEADER = "id;title;category;estimatedHours;status";
    private static final int EXPECTED_COLUMNS = 5;

    public LoadResult load(Path path) {
        if (path == null) {
            throw new DataLoadingException("Path cannot be null");
        }

        List<ProjectTask> tasks = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null || !header.trim().equals(EXPECTED_HEADER)) {
                throw new DataLoadingException("Invalid or missing header in " + path);
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                parseLine(line, lineNumber, tasks, errors);
            }
        } catch (IOException e) {
            throw new DataLoadingException("Cannot read " + path, e);
        }

        return new LoadResult(tasks, errors);
    }

    private void parseLine(String line, int lineNumber, List<ProjectTask> tasks, List<ValidationError> errors) {
        String[] parts = line.split(";", -1);
        if (parts.length != EXPECTED_COLUMNS) {
            errors.add(new ValidationError(lineNumber, "row", "Expected 5 columns, got " + parts.length));
            return;
        }

        String id = parts[0].trim();
        String title = parts[1].trim();
        String category = parts[2].trim();
        String hoursRaw = parts[3].trim();
        String statusRaw = parts[4].trim();

        if (id.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "id", "id cannot be blank"));
            return;
        }
        if (title.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "title", "title cannot be blank"));
            return;
        }
        if (category.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "category", "category cannot be blank"));
            return;
        }

        int estimatedHours;
        try {
            estimatedHours = Integer.parseInt(hoursRaw);
        } catch (NumberFormatException e) {
            errors.add(new ValidationError(lineNumber, "estimatedHours", "Invalid integer: " + hoursRaw));
            return;
        }

        if (estimatedHours <= 0) {
            errors.add(new ValidationError(lineNumber, "estimatedHours", "estimatedHours must be positive"));
            return;
        }

        TaskStatus status;
        try {
            status = TaskStatus.valueOf(statusRaw);
        } catch (IllegalArgumentException e) {
            errors.add(new ValidationError(lineNumber, "status", "Unknown status: " + statusRaw));
            return;
        }

        tasks.add(new ProjectTask(id, title, category, estimatedHours, status));
    }
}