package com.example.knowledgecheck;

public class Task {
    private String taskName;
    private String time;
    private String details;
    private boolean isCompleted; // Thêm biến này vì Adapter cần

    public Task() {}

    public Task(String taskName, String time, String details) {
        this.taskName = taskName;
        this.time = time;
        this.details = details;
        this.isCompleted = false;
    }

    // Adapter gọi getTitle
    public String getTitle() { return taskName; }
    public String getTaskName() { return taskName; }

    // Adapter gọi getDueTime
    public String getDueTime() { return time; }
    public String getTime() { return time; }

    // Adapter gọi getDescription
    public String getDescription() { return details; }
    public String getDetails() { return details; }

    // Adapter gọi isCompleted
    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }
}