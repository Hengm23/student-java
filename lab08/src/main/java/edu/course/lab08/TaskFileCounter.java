package edu.course.lab08;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

public final class TaskFileCounter implements TaskFunction<Path, Integer> {
    private static final String HEADER = "id;title;category;estimatedHours;status";
    private static final Set<String> STATUSES = Set.of("READY", "IN_PROGRESS", "DONE");

    @Override
    public Integer apply(Path file) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            if (!HEADER.equals(reader.readLine())) {
                throw new IOException("Invalid header in " + file);
            }
            int count = 0;
            String line;
            while ((line = reader.readLine()) != null) {
                if (isValid(line)) {
                    count++;
                }
            }
            return count;
        }
    }

    private boolean isValid(String line) {
        String[] fields = line.split(";", -1);
        if (fields.length != 5 || fields[0].isBlank() || fields[1].isBlank()
                || fields[2].isBlank() || !STATUSES.contains(fields[4].trim())) {
            return false;
        }
        try {
            return Integer.parseInt(fields[3].trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
