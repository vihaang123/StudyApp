package com.example.mad_project;

public class Task {
    private int id;
    private String title;
    private String deadline;
    private int status;

    public Task(int id, String title, String deadline, int status) {
        this.id = id;
        this.title = title;
        this.deadline = deadline;
        this.status = status;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDeadline() { return deadline; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
}
