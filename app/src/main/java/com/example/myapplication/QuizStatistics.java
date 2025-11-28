package com.example.myapplication;
public class QuizStatistics {
    private String quizId;
    private int totalAttempts;
    private double averageScore;
    private int highestScore;
    private int lowestScore;

    public QuizStatistics(String quizId) {
        this.quizId = quizId;
        this.totalAttempts = 0;
        this.averageScore = 0.0;
        this.highestScore = 0;
        this.lowestScore = 0;
    }

    // Getters et Setters
    public String getQuizId() { return quizId; }
    public void setQuizId(String quizId) { this.quizId = quizId; }

    public int getTotalAttempts() { return totalAttempts; }
    public void setTotalAttempts(int totalAttempts) { this.totalAttempts = totalAttempts; }

    public double getAverageScore() { return averageScore; }
    public void setAverageScore(double averageScore) { this.averageScore = averageScore; }

    public int getHighestScore() { return highestScore; }
    public void setHighestScore(int highestScore) { this.highestScore = highestScore; }

    public int getLowestScore() { return lowestScore; }
    public void setLowestScore(int lowestScore) { this.lowestScore = lowestScore; }
}