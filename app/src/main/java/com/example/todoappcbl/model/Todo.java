package com.example.todoappcbl.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/*
* Represents a task with:
id, title, description, dueDate, completed, username, tags, priority, createdAt.
* */

/**
 * Todo model class to represent a todo item to parse data using getters and setters
 */
public class Todo implements Serializable {
    private String id;
    private String title;
    private String description;
    private Date dueDate;
    private boolean completed;
    private String username; // Owner of the todo item
    private List<String> tags;
    private Date createdAt;
    private String priority; // Priority level (High, Medium, Low)
    
    // Default constructor
    public Todo() {
        this.id = UUID.randomUUID().toString();
        this.completed = false;
        this.tags = new ArrayList<>();
        this.createdAt = new Date();
    }
    
    // Constructor with parameters
    public Todo(String title, String description, Date dueDate, String username) {
        this();
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.username = username;
    }
    
    // Constructor with parameters including tags
    public Todo(String title, String description, Date dueDate, String username, List<String> tags) {
        this(title, description, dueDate, username);
        if (tags != null) {
            this.tags = tags;
        }
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Date getDueDate() {
        return dueDate;
    }
    
    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }
    
    public boolean isCompleted() {
        return completed;
    }
    
    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public List<String> getTags() {
        return tags;
    }
    
    public void setTags(List<String> tags) {
        this.tags = tags;
    }
    
    public void addTag(String tag) {
        if (this.tags == null) {
            this.tags = new ArrayList<>();
        }
        this.tags.add(tag);
    }
    
    public void removeTag(String tag) {
        if (this.tags != null) {
            this.tags.remove(tag);
        }
    }
    
    public Date getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Todo todo = (Todo) obj;
        return id.equals(todo.id);
    }
    
    @Override
    public int hashCode() {
        return id.hashCode();
    }
}