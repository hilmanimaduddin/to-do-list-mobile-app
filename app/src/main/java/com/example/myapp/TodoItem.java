package com.example.myapp;

public class TodoItem {
    private String task;
    private boolean isCompleted;

    public TodoItem(String task, boolean isCompleted) {
        this.task = task;
        this.isCompleted = isCompleted;
    }

    public String getTask() {
        return task;
    }

    public void setTask(String task) {
        this.task = task;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }
}