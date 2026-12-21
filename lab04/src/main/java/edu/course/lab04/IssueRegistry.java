package edu.course.lab04;

import java.util.HashMap;

public class IssueRegistry {

    private final HashMap<IssueId, ProjectTask> tasks =
            new HashMap<>();

    public ProjectTask put(IssueId id, ProjectTask task) {
        return tasks.put(id, task);
    }

    public ProjectTask get(IssueId id) {
        return tasks.get(id);
    }

    public ProjectTask remove(IssueId id) {
        return tasks.remove(id);
    }

    public boolean containsKey(IssueId id) {
        return tasks.containsKey(id);
    }

    public int size() {
        return tasks.size();
    }
}