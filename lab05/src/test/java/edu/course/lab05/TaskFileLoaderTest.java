package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskFileLoaderTest {

    private final TaskFileLoader loader = new TaskFileLoader();

    @TempDir
    Path tempDir;

    @Test
    void shouldLoadValidFile() throws IOException {
        Path file = tempDir.resolve("valid.txt");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;8;READY",
                "T-102;Fix login;frontend;4;IN_PROGRESS"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(2, result.getTasks().size());
        assertTrue(result.getErrors().isEmpty());
        assertEquals(new ProjectTask("T-101", "Prepare release", "backend", 8, TaskStatus.READY), result.getTasks().get(0));
    }

    @Test
    void shouldSupportCyrillicAndUnicode() throws IOException {
        Path file = tempDir.resolve("unicode.txt");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "Т-201;Настроить сервер;бэкенд;12;DONE"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(1, result.getTasks().size());
        assertTrue(result.getErrors().isEmpty());
        assertEquals("Настроить сервер", result.getTasks().get(0).getTitle());
        assertEquals("бэкенд", result.getTasks().get(0).getCategory());
    }

    @Test
    void shouldReportEmptyField() throws IOException {
        Path file = tempDir.resolve("empty-field.txt");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;;backend;8;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("title", result.getErrors().get(0).getField());
    }

    @Test
    void shouldReportInvalidNumber() throws IOException {
        Path file = tempDir.resolve("bad-number.txt");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;abc;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("estimatedHours", result.getErrors().get(0).getField());
    }

    @Test
    void shouldReportUnknownStatus() throws IOException {
        Path file = tempDir.resolve("bad-status.txt");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;8;ARCHIVED"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("status", result.getErrors().get(0).getField());
    }

    @Test
    void shouldReportWrongColumnCount() throws IOException {
        Path file = tempDir.resolve("bad-columns.txt");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;8"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("row", result.getErrors().get(0).getField());
    }

    @Test
    void shouldProcessValidAndInvalidRowsTogether() throws IOException {
        Path file = tempDir.resolve("mixed.txt");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Valid task 1;backend;5;READY",
                "T-102;Bad hours;backend;-3;READY",
                "T-103;Valid task 2;qa;2;DONE",
                "T-104;Bad status;qa;2;UNKNOWN"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(2, result.getTasks().size());
        assertEquals(2, result.getErrors().size());
        assertEquals(3, result.getErrors().get(0).getLineNumber());
        assertEquals(5, result.getErrors().get(1).getLineNumber());
    }

    @Test
    void shouldThrowDataLoadingExceptionWhenFileMissing() {
        Path missing = tempDir.resolve("does-not-exist.txt");

        DataLoadingException ex = assertThrows(DataLoadingException.class, () -> loader.load(missing));

        assertInstanceOf(IOException.class, ex.getCause());
    }
}