package edu.course.lab06;

public class ProjectTask {

    private final int id;
    private final String title;
    private final int estimatedHours;
    private final TaskStatus status;
    private final String category;

    public ProjectTask(int id, String title, int estimatedHours,
                       TaskStatus status, String category) {
        this.id = id;
        this.title = title;
        this.estimatedHours = estimatedHours;
        this.status = status;
        this.category = category;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getEstimatedHours() {
        return estimatedHours;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public String getCategory() {
        return category;
    }
}