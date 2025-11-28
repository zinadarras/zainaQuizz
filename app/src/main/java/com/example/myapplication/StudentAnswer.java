package com.example.myapplication;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class StudentAnswer implements Serializable {
    private String questionId;
    private List<String> selectedAnswerIds;
    private String textAnswer;
    private boolean isCorrect;
    private int pointsEarned;
    private String feedback;

    public StudentAnswer() {
        this.selectedAnswerIds = new ArrayList<>();
    }

    public StudentAnswer(String questionId) {
        this();
        this.questionId = questionId;
    }

    // Getters et Setters
    public String getQuestionId() { return questionId; }
    public void setQuestionId(String questionId) { this.questionId = questionId; }

    public List<String> getSelectedAnswerIds() { return selectedAnswerIds; }
    public void setSelectedAnswerIds(List<String> selectedAnswerIds) {
        this.selectedAnswerIds = selectedAnswerIds;
    }

    public String getTextAnswer() { return textAnswer; }
    public void setTextAnswer(String textAnswer) { this.textAnswer = textAnswer; }

    public boolean isCorrect() { return isCorrect; }
    public void setCorrect(boolean correct) { isCorrect = correct; }

    public int getPointsEarned() { return pointsEarned; }
    public void setPointsEarned(int pointsEarned) { this.pointsEarned = pointsEarned; }

    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }

    public void addSelectedAnswerId(String answerId) {
        if (!selectedAnswerIds.contains(answerId)) {
            selectedAnswerIds.add(answerId);
        }
    }

    public void removeSelectedAnswerId(String answerId) {
        selectedAnswerIds.remove(answerId);
    }
}