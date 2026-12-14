package edu.course.lab07;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Comparator;
import java.util.Optional;

public class DataAnalytics {

    public List<ProjectTask> filterByStatus(
            List<ProjectTask> tasks, TaskStatus status) {

        return tasks.stream()
                .filter(task -> task.getStatus() == status)
                .toList();
    }


    public List<String> normalizedCategories(List<ProjectTask> tasks) {
        return tasks.stream()
                .map(ProjectTask::getCategory)
                .map(category -> category.trim().toLowerCase(Locale.ROOT))
                .sorted()
                .toList();
    }
    public Map<String, Long> countByCategory(List<ProjectTask> tasks) {
        return tasks.stream()
                .collect(Collectors.groupingBy(
                        ProjectTask::getCategory,
                        Collectors.counting()
                ));
    }
    public Optional<ProjectTask> findMaxEffort(List<ProjectTask> tasks) {
        return tasks.stream()
                .max(Comparator.comparingInt(ProjectTask::getEstimatedHours));
    }
    public List<ProjectTask> sortTasks(List<ProjectTask> tasks) {
        return tasks.stream()
                .sorted(Comparator.comparingInt(ProjectTask::getEstimatedHours)
                        .thenComparingInt(ProjectTask::getId))
                .toList();
    }
}