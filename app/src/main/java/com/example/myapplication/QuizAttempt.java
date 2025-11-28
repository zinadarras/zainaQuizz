package com.example.myapplication;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuizAttempt implements Serializable {
    private String id;
    private String quizId;
    private String studentId;
    private Date startTime;
    private Date endTime;
    private int score;
    private int totalPoints;
    private double percentage;
    private boolean isCompleted;
    private Map<String, StudentAnswer> studentAnswers;

    public QuizAttempt() {
        this.studentAnswers = new HashMap<>();
        this.startTime = new Date();
        this.isCompleted = false;
    }

    public QuizAttempt(String id, String quizId, String studentId) {
        this();
        this.id = id;
        this.quizId = quizId;
        this.studentId = studentId;
    }

    // Getters et Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getQuizId() { return quizId; }
    public void setQuizId(String quizId) { this.quizId = quizId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public Date getStartTime() { return startTime; }
    public void setStartTime(Date startTime) { this.startTime = startTime; }

    public Date getEndTime() { return endTime; }
    public void setEndTime(Date endTime) { this.endTime = endTime; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getTotalPoints() { return totalPoints; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }

    public double getPercentage() { return percentage; }
    public void setPercentage(double percentage) { this.percentage = percentage; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    public Map<String, StudentAnswer> getStudentAnswers() { return studentAnswers; }
    public void setStudentAnswers(Map<String, StudentAnswer> studentAnswers) {
        this.studentAnswers = studentAnswers;
    }

    public void addStudentAnswer(String questionId, StudentAnswer answer) {
        this.studentAnswers.put(questionId, answer);
    }

    public long getDurationInMinutes() {
        if (startTime != null && endTime != null) {
            return (endTime.getTime() - startTime.getTime()) / (1000 * 60);
        }
        return 0;
    }
}
