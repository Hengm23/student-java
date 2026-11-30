package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TaskAnalytics {

    public Map<TaskStatus, Integer> countByStatus(
            List<ProjectTask> tasks) {

        Map<TaskStatus, Integer> result = new LinkedHashMap<>();

        for (ProjectTask task : tasks) {
            TaskStatus status = task.getStatus();

            result.put(status,
                    result.getOrDefault(status, 0) + 1);
        }

        return result;
    }

    public Set<String> uniqueCategories(
            List<ProjectTask> tasks) {

        Set<String> result = new LinkedHashSet<>();

        for (ProjectTask task : tasks) {
            result.add(task.getCategory());
        }

        return result;
    }

    public List<ProjectTask> sortTasks(
            List<ProjectTask> tasks) {

        List<ProjectTask> result = new ArrayList<>(tasks);

        result.sort(
                Comparator.comparingInt(ProjectTask::getEstimatedHours)
                        .thenComparingInt(ProjectTask::getId)
        );

        return result;
    }
}