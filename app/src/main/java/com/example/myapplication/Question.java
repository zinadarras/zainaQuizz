package com.example.myapplication;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Question implements Serializable {
    public enum QuestionType {
        MULTIPLE_CHOICE,
        TRUE_FALSE,
        SHORT_ANSWER
    }

    private String id;
    private String quizId;
    private String questionText;
    private QuestionType type;
    private int points;
    private int orderIndex;
    private List<Answer> answers;
    private String correctAnswer; // Pour TRUE_FALSE et SHORT_ANSWER
    private String explanation;

    public Question() {
        this.answers = new ArrayList<>();
    }

    public Question(String id, String questionText, QuestionType type, int points) {
        this();
        this.id = id;
        this.questionText = questionText;
        this.type = type;
        this.points = points;
    }

    // Getters et Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getQuizId() { return quizId; }
    public void setQuizId(String quizId) { this.quizId = quizId; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }

    public QuestionType getType() { return type; }
    public void setType(QuestionType type) { this.type = type; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public int getOrderIndex() { return orderIndex; }
    public void setOrderIndex(int orderIndex) { this.orderIndex = orderIndex; }

    public List<Answer> getAnswers() { return answers; }
    public void setAnswers(List<Answer> answers) { this.answers = answers; }

    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public void addAnswer(Answer answer) {
        this.answers.add(answer);
    }

    public List<Answer> getCorrectAnswers() {
        List<Answer> correct = new ArrayList<>();
        for (Answer answer : answers) {
            if (answer.isCorrect()) {
                correct.add(answer);
            }
        }
        return correct;
    }
}

