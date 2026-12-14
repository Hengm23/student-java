package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.List;

import java.util.Map;

import java.util.Optional;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    private final List<ProjectTask> tasks = List.of(
            new ProjectTask(1, "Authorization", 5,
                    TaskStatus.NEW, "Backend"),

            new ProjectTask(4, "Testing", 3,
                    TaskStatus.IN_PROGRESS, "Testing"),

            new ProjectTask(3, "Database", 7,
                    TaskStatus.NEW, "Backend"),

            new ProjectTask(2, "Interface", 3,
                    TaskStatus.DONE, "Frontend"),

            new ProjectTask(5, "Registration", 2,
                    TaskStatus.DONE, "Backend")
    );

    @Test
    void testFilterByStatus() {
        List<ProjectTask> result =
                analytics.filterByStatus(tasks, TaskStatus.NEW);

        assertEquals(2, result.size());
        assertEquals(1, result.get(0).getId());
        assertEquals(3, result.get(1).getId());
    }

    @Test
    void testFilterEmptyResult() {
        List<ProjectTask> result =
                analytics.filterByStatus(
                        List.of(tasks.get(0)), TaskStatus.DONE
                );

        assertTrue(result.isEmpty());
    }

    @Test
    void testNormalizedCategories() {
        List<String> result =
                analytics.normalizedCategories(tasks);

        assertEquals(
                List.of("backend", "backend", "backend",
                        "frontend", "testing"),
                result
        );
    }

    @Test
    void testCountByCategory() {
        Map<String, Long> result =
                analytics.countByCategory(tasks);

        assertEquals(3L, result.get("Backend"));
        assertEquals(1L, result.get("Frontend"));
        assertEquals(1L, result.get("Testing"));
        assertEquals(3, result.size());
    }

    @Test
    void testFindMaxEffort() {
        Optional<ProjectTask> result =
                analytics.findMaxEffort(tasks);

        assertTrue(result.isPresent());
        assertEquals(7, result.orElseThrow().getEstimatedHours());
        assertEquals(3, result.orElseThrow().getId());
    }

    @Test
    void testFindMaxEffortEmpty() {
        assertTrue(analytics.findMaxEffort(List.of()).isEmpty());
    }

    @Test
    void testSortTasks() {
        List<ProjectTask> result = analytics.sortTasks(tasks);

        assertEquals(5, result.get(0).getId());
        assertEquals(2, result.get(1).getId());
        assertEquals(4, result.get(2).getId());
        assertEquals(1, result.get(3).getId());
        assertEquals(3, result.get(4).getId());
    }

    @Test
    void testEmptyList() {
        List<ProjectTask> empty = List.of();

        assertTrue(analytics.filterByStatus(empty, TaskStatus.NEW).isEmpty());
        assertTrue(analytics.normalizedCategories(empty).isEmpty());
        assertTrue(analytics.countByCategory(empty).isEmpty());
        assertTrue(analytics.findMaxEffort(empty).isEmpty());
        assertTrue(analytics.sortTasks(empty).isEmpty());
    }

    @Test
    void testSingleElement() {
        ProjectTask task = tasks.get(0);
        List<ProjectTask> single = List.of(task);

        assertEquals(single,
                analytics.filterByStatus(single, TaskStatus.NEW));

        assertEquals(List.of("backend"),
                analytics.normalizedCategories(single));

        assertEquals(Map.of("Backend", 1L),
                analytics.countByCategory(single));

        assertEquals(Optional.of(task),
                analytics.findMaxEffort(single));

        assertEquals(single, analytics.sortTasks(single));
    }

    @Test
    void testOriginalListNotChanged() {
        List<ProjectTask> original = new ArrayList<>(tasks);
        List<ProjectTask> copy = new ArrayList<>(original);

        analytics.filterByStatus(original, TaskStatus.NEW);
        analytics.normalizedCategories(original);
        analytics.countByCategory(original);
        analytics.findMaxEffort(original);
        analytics.sortTasks(original);

        assertEquals(copy, original);
    }
}