package com.example.myapplication;

import com.example.myapplication.Answer;
import com.example.myapplication.Question;
import com.example.myapplication.Quiz;
import com.example.myapplication.QuizAttempt;
import com.example.myapplication.QuizStatistics;
import com.example.myapplication.StudentAnswer;

import java.util.*;

public class QuizManager {
    private static QuizManager instance;
    private Map<String, Quiz> quizzes;
    private Map<String, List<QuizAttempt>> quizAttempts;

    private QuizManager() {
        this.quizzes = new HashMap<>();
        this.quizAttempts = new HashMap<>();
    }

    public static synchronized QuizManager getInstance() {
        if (instance == null) {
            instance = new QuizManager();
        }
        return instance;
    }

    // US12: Créer, modifier et supprimer des quiz (Enseignant)

    public Quiz createQuiz(Quiz quiz) {
        if (quiz.getId() == null) {
            quiz.setId(generateQuizId());
        }
        quizzes.put(quiz.getId(), quiz);
        return quiz;
    }

    public Quiz updateQuiz(Quiz quiz) {
        if (quiz.getId() == null || !quizzes.containsKey(quiz.getId())) {
            throw new IllegalArgumentException("Quiz non trouvé");
        }
        quizzes.put(quiz.getId(), quiz);
        return quiz;
    }

    public boolean deleteQuiz(String quizId) {
        if (quizzes.containsKey(quizId)) {
            quizzes.remove(quizId);
            quizAttempts.remove(quizId);
            return true;
        }
        return false;
    }

    public Quiz getQuiz(String quizId) {
        return quizzes.get(quizId);
    }

    public List<Quiz> getQuizzesByCourse(String courseId) {
        List<Quiz> courseQuizzes = new ArrayList<>();
        for (Quiz quiz : quizzes.values()) {
            if (quiz.getCourseId().equals(courseId)) {
                courseQuizzes.add(quiz);
            }
        }
        return courseQuizzes;
    }

    public List<Quiz> getQuizzesByTeacher(String teacherId) {
        List<Quiz> teacherQuizzes = new ArrayList<>();
        for (Quiz quiz : quizzes.values()) {
            if (quiz.getTeacherId().equals(teacherId)) {
                teacherQuizzes.add(quiz);
            }
        }
        return teacherQuizzes;
    }

    // Gestion des questions

    public Question addQuestionToQuiz(String quizId, Question question) {
        Quiz quiz = quizzes.get(quizId);
        if (quiz == null) {
            throw new IllegalArgumentException("Quiz non trouvé");
        }

        if (question.getId() == null) {
            question.setId(generateQuestionId());
        }
        question.setQuizId(quizId);
        question.setOrderIndex(quiz.getQuestions().size());

        for (Answer answer : question.getAnswers()) {
            if (answer.getId() == null) {
                answer.setId(generateAnswerId());
            }
        }

        quiz.addQuestion(question);

        return question;
    }

    private String generateAnswerId() {
        return "ANS_" + UUID.randomUUID().toString();
    }

    public boolean updateQuestion(String quizId, Question question) {
        Quiz quiz = quizzes.get(quizId);
        if (quiz == null) return false;

        List<Question> questions = quiz.getQuestions();
        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).getId().equals(question.getId())) {
                questions.set(i, question);
                return true;
            }
        }
        return false;
    }

    public boolean deleteQuestion(String quizId, String questionId) {
        Quiz quiz = quizzes.get(quizId);
        if (quiz == null) return false;

        List<Question> questions = quiz.getQuestions();
        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).getId().equals(questionId)) {
                questions.remove(i);
                // Réorganiser les indices
                for (int j = i; j < questions.size(); j++) {
                    questions.get(j).setOrderIndex(j);
                }
                return true;
            }
        }
        return false;
    }

    // US13: Passer des quiz (Étudiant)

    public QuizAttempt startQuizAttempt(String quizId, String studentId) {
        Quiz quiz = quizzes.get(quizId);
        if (quiz == null) {
            throw new IllegalArgumentException("Quiz non trouvé");
        }

        if (!quiz.isAvailable()) {
            throw new IllegalStateException("Quiz non disponible");
        }

        QuizAttempt attempt = new QuizAttempt(
                generateAttemptId(),
                quizId,
                studentId
        );
        attempt.setTotalPoints(quiz.getTotalPoints());

        if (!quizAttempts.containsKey(quizId)) {
            quizAttempts.put(quizId, new ArrayList<>());
        }
        quizAttempts.get(quizId).add(attempt);

        return attempt;
    }

    public void saveAnswer(String attemptId, String questionId, StudentAnswer answer) {
        QuizAttempt attempt = findAttemptById(attemptId);
        if (attempt == null) {
            throw new IllegalArgumentException("Tentative non trouvée");
        }

        if (attempt.isCompleted()) {
            throw new IllegalStateException("Quiz déjà complété");
        }

        answer.setQuestionId(questionId);
        attempt.addStudentAnswer(questionId, answer);
    }

    public QuizAttempt submitQuiz(String attemptId) {
        QuizAttempt attempt = findAttemptById(attemptId);
        if (attempt == null) {
            throw new IllegalArgumentException("Tentative non trouvée");
        }

        if (attempt.isCompleted()) {
            throw new IllegalStateException("Quiz déjà complété");
        }

        attempt.setEndTime(new Date());
        attempt.setCompleted(true);

        // US14: Correction automatique
        gradeQuiz(attempt);

        return attempt;
    }

    // US14: Correction automatique et calcul des scores

    private void gradeQuiz(QuizAttempt attempt) {
        Quiz quiz = quizzes.get(attempt.getQuizId());
        if (quiz == null) return;

        int totalScore = 0;

        for (Question question : quiz.getQuestions()) {
            StudentAnswer studentAnswer = attempt.getStudentAnswers().get(question.getId());

            if (studentAnswer == null) {
                // Pas de réponse
                studentAnswer = new StudentAnswer(question.getId());
                studentAnswer.setCorrect(false);
                studentAnswer.setPointsEarned(0);
                attempt.addStudentAnswer(question.getId(), studentAnswer);
                continue;
            }

            int pointsEarned = gradeQuestion(question, studentAnswer);
            studentAnswer.setPointsEarned(pointsEarned);
            totalScore += pointsEarned;
        }

        attempt.setScore(totalScore);
        attempt.setTotalPoints(quiz.getTotalPoints());

        if (quiz.getTotalPoints() > 0) {
            double percentage = (totalScore * 100.0) / quiz.getTotalPoints();
            attempt.setPercentage(percentage);
        }
    }

    private int gradeQuestion(Question question, StudentAnswer studentAnswer) {
        switch (question.getType()) {
            case MULTIPLE_CHOICE:
                return gradeMultipleChoice(question, studentAnswer);

            case TRUE_FALSE:
                return gradeTrueFalse(question, studentAnswer);

            case SHORT_ANSWER:
                return gradeShortAnswer(question, studentAnswer);

            default:
                return 0;
        }
    }

    private int gradeMultipleChoice(Question question, StudentAnswer studentAnswer) {
        List<Answer> correctAnswers = question.getCorrectAnswers();
        List<String> correctIds = new ArrayList<>();
        for (Answer answer : correctAnswers) {
            correctIds.add(answer.getId());
        }

        List<String> selectedIds = studentAnswer.getSelectedAnswerIds();

        // ADD THIS: Check if selectedIds is null or empty
        if (selectedIds == null || selectedIds.isEmpty()) {
            studentAnswer.setCorrect(false);
            studentAnswer.setFeedback("Aucune réponse sélectionnée. " +
                    (question.getExplanation() != null ? question.getExplanation() : ""));
            return 0;
        }

        // Check exact match: all correct IDs selected, no incorrect IDs selected
        boolean isCorrect = correctIds.size() == selectedIds.size() &&
                correctIds.containsAll(selectedIds) &&
                selectedIds.containsAll(correctIds);

        studentAnswer.setCorrect(isCorrect);

        if (isCorrect) {
            studentAnswer.setFeedback("Correct !");
            return question.getPoints();
        } else {
            studentAnswer.setFeedback("Incorrect. " +
                    (question.getExplanation() != null ? question.getExplanation() : ""));
            return 0;
        }
    }

    private int gradeTrueFalse(Question question, StudentAnswer studentAnswer) {
        String studentResponseText = studentAnswer.getTextAnswer();
        String correctAnswer = question.getCorrectAnswer();

        boolean isCorrect = studentResponseText != null &&
                studentResponseText.equalsIgnoreCase(correctAnswer);

        studentAnswer.setCorrect(isCorrect);

        if (isCorrect) {
            studentAnswer.setFeedback("Correct !");
            return question.getPoints();
        } else {
            studentAnswer.setFeedback("Incorrect. La bonne réponse est : " + correctAnswer +
                    (question.getExplanation() != null ? "\n" + question.getExplanation() : ""));
            return 0;
        }
    }

    private int gradeShortAnswer(Question question, StudentAnswer studentAnswer) {
        String studentResponseText = studentAnswer.getTextAnswer();
        String correctAnswer = question.getCorrectAnswer();

        if (studentResponseText == null || correctAnswer == null) {
            studentAnswer.setCorrect(false);
            studentAnswer.setFeedback("Aucune réponse fournie");
            return 0;
        }

        // Normaliser les réponses (enlever espaces, mettre en minuscule)
        String normalizedStudent = studentResponseText.trim().toLowerCase();
        String normalizedCorrect = correctAnswer.trim().toLowerCase();

        boolean isCorrect = normalizedStudent.equals(normalizedCorrect);
        studentAnswer.setCorrect(isCorrect);

        if (isCorrect) {
            studentAnswer.setFeedback("Correct !");
            return question.getPoints();
        } else {
            studentAnswer.setFeedback("Incorrect. La bonne réponse est : " + correctAnswer +
                    (question.getExplanation() != null ? "\n" + question.getExplanation() : ""));
            return 0;
        }
    }

    // Récupération des résultats

    public QuizAttempt getAttempt(String attemptId) {
        return findAttemptById(attemptId);
    }

    public List<QuizAttempt> getStudentAttempts(String studentId) {
        List<QuizAttempt> studentAttempts = new ArrayList<>();
        for (List<QuizAttempt> attempts : quizAttempts.values()) {
            for (QuizAttempt attempt : attempts) {
                if (attempt.getStudentId().equals(studentId)) {
                    studentAttempts.add(attempt);
                }
            }
        }
        return studentAttempts;
    }

    public List<QuizAttempt> getQuizAttempts(String quizId) {
        return quizAttempts.getOrDefault(quizId, new ArrayList<>());
    }

    public QuizStatistics getQuizStatistics(String quizId) {
        List<QuizAttempt> attempts = getQuizAttempts(quizId);
        if (attempts.isEmpty()) {
            return new QuizStatistics(quizId);
        }

        QuizStatistics stats = new QuizStatistics(quizId);
        int totalScore = 0;
        int completedAttempts = 0;

        for (QuizAttempt attempt : attempts) {
            if (attempt.isCompleted()) {
                totalScore += attempt.getScore();
                completedAttempts++;

                if (attempt.getScore() > stats.getHighestScore()) {
                    stats.setHighestScore(attempt.getScore());
                }
                if (stats.getLowestScore() == 0 || attempt.getScore() < stats.getLowestScore()) {
                    stats.setLowestScore(attempt.getScore());
                }
            }
        }

        stats.setTotalAttempts(completedAttempts);
        if (completedAttempts > 0) {
            stats.setAverageScore((double) totalScore / completedAttempts);
        }

        return stats;
    }

    // Méthodes utilitaires

    private QuizAttempt findAttemptById(String attemptId) {
        for (List<QuizAttempt> attempts : quizAttempts.values()) {
            for (QuizAttempt attempt : attempts) {
                if (attempt.getId().equals(attemptId)) {
                    return attempt;
                }
            }
        }
        return null;
    }

    private String generateQuizId() {
        return "QUIZ_" + UUID.randomUUID().toString();
    }

    private String generateQuestionId() {
        return "Q_" + UUID.randomUUID().toString();
    }

    private String generateAttemptId() {
        return "ATT_" + UUID.randomUUID().toString();
    }
}