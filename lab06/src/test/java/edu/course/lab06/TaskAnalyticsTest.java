package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TaskAnalyticsTest {

    private final TaskAnalytics analytics = new TaskAnalytics();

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
    void testCountByStatus() {
        Map<TaskStatus, Integer> result =
                analytics.countByStatus(tasks);

        assertEquals(2, result.get(TaskStatus.NEW));
        assertEquals(2, result.get(TaskStatus.DONE));
        assertEquals(1, result.get(TaskStatus.IN_PROGRESS));
        assertEquals(3, result.size());
    }

    @Test
    void testUniqueCategories() {
        Set<String> result =
                analytics.uniqueCategories(tasks);

        assertEquals(
                Set.of("Backend", "Frontend", "Testing"),
                result
        );
    }

    @Test
    void testSortTasks() {
        List<ProjectTask> result =
                analytics.sortTasks(tasks);

        assertEquals(5, result.get(0).getId());
        assertEquals(2, result.get(1).getId());
        assertEquals(4, result.get(2).getId());
        assertEquals(1, result.get(3).getId());
        assertEquals(3, result.get(4).getId());
    }

    @Test
    void testOriginalListNotChanged() {
        List<ProjectTask> original = new ArrayList<>(tasks);
        List<ProjectTask> copy = new ArrayList<>(original);

        List<ProjectTask> result =
                analytics.sortTasks(original);

        assertEquals(copy, original);
        assertNotSame(original, result);
    }

    @Test
    void testEmptyList() {
        List<ProjectTask> empty = List.of();

        assertTrue(analytics.countByStatus(empty).isEmpty());
        assertTrue(analytics.uniqueCategories(empty).isEmpty());
        assertTrue(analytics.sortTasks(empty).isEmpty());
    }
}