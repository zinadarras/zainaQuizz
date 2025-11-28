package com.example.myapplication;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Quiz implements Serializable {
    private String id;
    private String title;
    private String description;
    private String courseId;
    private String teacherId;
    private int duration; // en minutes
    private Date createdAt;
    private Date startDate;
    private Date endDate;
    private boolean isActive;
    private int totalPoints;
    private List<Question> questions;

    public Quiz() {
        this.questions = new ArrayList<>();
        this.createdAt = new Date();
        this.isActive = true;
    }

    public Quiz(String id, String title, String description, String courseId, String teacherId) {
        this();
        this.id = id;
        this.title = title;
        this.description = description;
        this.courseId = courseId;
        this.teacherId = teacherId;
    }

    // Getters et Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }

    public Date getEndDate() { return endDate; }
    public void setEndDate(Date endDate) { this.endDate = endDate; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public int getTotalPoints() { return totalPoints; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }

    public List<Question> getQuestions() { return questions; }
    public void setQuestions(List<Question> questions) {
        this.questions = questions;
        calculateTotalPoints();
    }

    public void addQuestion(Question question) {
        this.questions.add(question);
        calculateTotalPoints();
    }

    public void removeQuestion(Question question) {
        this.questions.remove(question);
        calculateTotalPoints();
    }

    private void calculateTotalPoints() {
        totalPoints = 0;
        for (Question q : questions) {
            totalPoints += q.getPoints();
        }
    }

    public boolean isAvailable() {
        Date now = new Date();
        return isActive &&
                (startDate == null || now.after(startDate)) &&
                (endDate == null || now.before(endDate));
    }
}