package com.example.cst2335_lab5;

public class TodoItem {
    long id;
    String text;
    boolean urgent;

    public TodoItem(long id, String text, boolean urgent) {
        this.id = id;
        this.text = text;
        this.urgent = urgent;
    }

    public long getId() { return id; }
    public String getText() { return text; }
    public boolean isUrgent() { return urgent; }
}
