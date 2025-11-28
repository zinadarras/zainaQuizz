package com.example.myapplication;

import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.DecimalFormat;
import java.util.List;

public class QuizResultActivity extends AppCompatActivity {

    private TextView tvScore, tvPercentage, tvMessage, tvDuration;
    private ProgressBar progressBar;
    private RecyclerView recyclerView;
    private Button btnClose;

    private QuizAttempt attempt;
    private Quiz quiz;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_result);

        String attemptId = getIntent().getStringExtra("attemptId");
        attempt = QuizManager.getInstance().getAttempt(attemptId);

        if (attempt == null) {
            Toast.makeText(this, "Résultats introuvables", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        quiz = QuizManager.getInstance().getQuiz(attempt.getQuizId());

        initViews();
        displayResults();
        setupQuestionReview();
    }

    private void initViews() {
        tvScore = findViewById(R.id.tvScore);
        tvPercentage = findViewById(R.id.tvPercentage);
        tvMessage = findViewById(R.id.tvMessage);
        tvDuration = findViewById(R.id.tvDuration);
        progressBar = findViewById(R.id.progressBar);
        recyclerView = findViewById(R.id.recyclerViewResults);
        btnClose = findViewById(R.id.btnClose);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        btnClose.setOnClickListener(v -> finish());
    }

    private void displayResults() {

        tvScore.setText(attempt.getScore() + " / " + attempt.getTotalPoints());

        DecimalFormat df = new DecimalFormat("#.##");
        tvPercentage.setText(df.format(attempt.getPercentage()) + "%");

        progressBar.setMax(100);
        progressBar.setProgress((int) attempt.getPercentage());

        long duration = attempt.getDurationInMinutes();
        tvDuration.setText("Durée: " + duration + " minute(s)");

        String message = getResultMessage(attempt.getPercentage());
        tvMessage.setText(message);

        int color = getResultColor(attempt.getPercentage());
        tvPercentage.setTextColor(color);
        progressBar.getProgressDrawable().setColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN);
    }

    private String getResultMessage(double percentage) {
        if (percentage >= 90) return "Excellent travail ! 🎉";
        if (percentage >= 75) return "Très bien ! 👍";
        if (percentage >= 60) return "Bon travail !";
        if (percentage >= 50) return "Passable. Continuez à étudier.";
        return "Vous devez réviser davantage.";
    }

    private int getResultColor(double percentage) {
        if (percentage >= 75) return Color.parseColor("#4CAF50");
        if (percentage >= 50) return Color.parseColor("#FF9800");
        return Color.parseColor("#F44336");
    }

    private void setupQuestionReview() {
        List<Question> questions = quiz.getQuestions();
        ResultAdapter adapter = new ResultAdapter(questions, attempt);
        recyclerView.setAdapter(adapter);
    }

    // ------------------------------
    // ADAPTER
    // ------------------------------

    private class ResultAdapter extends RecyclerView.Adapter<ResultViewHolder> {

        private List<Question> questions;
        private QuizAttempt attempt;

        public ResultAdapter(List<Question> questions, QuizAttempt attempt) {
            this.questions = questions;
            this.attempt = attempt;
        }

        @Override
        public ResultViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_question_result, parent, false);
            return new ResultViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ResultViewHolder holder, int position) {
            Question question = questions.get(position);
            StudentAnswer studentAnswer = attempt.getStudentAnswers() != null
                    ? attempt.getStudentAnswers().get(question.getId())
                    : null;

            holder.bind(question, studentAnswer, position + 1);
        }

        @Override
        public int getItemCount() {
            return questions.size();
        }
    }

    // ------------------------------
    // VIEW HOLDER
    // ------------------------------

    private class ResultViewHolder extends RecyclerView.ViewHolder {

        TextView tvQuestionNumber, tvQuestionText, tvYourAnswer,
                tvCorrectAnswer, tvPoints, tvFeedback, tvExplanation;
        ImageView ivStatus;
        View layoutCorrectAnswer;

        public ResultViewHolder(View itemView) {
            super(itemView);

            tvQuestionNumber = itemView.findViewById(R.id.tvQuestionNumber);
            tvQuestionText = itemView.findViewById(R.id.tvQuestionText);
            tvYourAnswer = itemView.findViewById(R.id.tvYourAnswer);
            tvCorrectAnswer = itemView.findViewById(R.id.tvCorrectAnswer);
            tvPoints = itemView.findViewById(R.id.tvPoints);
            tvFeedback = itemView.findViewById(R.id.tvFeedback);
            tvExplanation = itemView.findViewById(R.id.tvExplanation);
            ivStatus = itemView.findViewById(R.id.ivStatus);
            layoutCorrectAnswer = itemView.findViewById(R.id.layoutCorrectAnswer);
        }

        public void bind(Question question, StudentAnswer studentAnswer, int number) {

            tvQuestionNumber.setText("Question " + number);
            tvQuestionText.setText(question.getQuestionText());

            if (studentAnswer != null) {

                tvPoints.setText(studentAnswer.getPointsEarned() + " / " + question.getPoints() + " points");

                if (studentAnswer.isCorrect()) {
                    ivStatus.setImageResource(android.R.drawable.checkbox_on_background);
                    ivStatus.setColorFilter(Color.parseColor("#4CAF50"));
                } else {
                    ivStatus.setImageResource(android.R.drawable.ic_delete);
                    ivStatus.setColorFilter(Color.parseColor("#F44336"));
                }

                tvYourAnswer.setText("Votre réponse: " +
                        formatStudentAnswer(question, studentAnswer));

                if (!studentAnswer.isCorrect()) {
                    tvCorrectAnswer.setText("Réponse correcte: " +
                            formatCorrectAnswer(question));
                    layoutCorrectAnswer.setVisibility(View.VISIBLE);
                } else {
                    layoutCorrectAnswer.setVisibility(View.GONE);
                }

                if (studentAnswer.getFeedback() != null) {
                    tvFeedback.setVisibility(View.VISIBLE);
                    tvFeedback.setText(studentAnswer.getFeedback());
                } else {
                    tvFeedback.setVisibility(View.GONE);
                }

                if (question.getExplanation() != null && !question.getExplanation().isEmpty()) {
                    tvExplanation.setVisibility(View.VISIBLE);
                    tvExplanation.setText("💡 " + question.getExplanation());
                } else {
                    tvExplanation.setVisibility(View.GONE);
                }

            } else {

                tvPoints.setText("0 / " + question.getPoints() + " points");
                tvYourAnswer.setText("Pas de réponse");

                ivStatus.setImageResource(android.R.drawable.ic_delete);
                ivStatus.setColorFilter(Color.GRAY);

                tvCorrectAnswer.setText("Réponse correcte: " +
                        formatCorrectAnswer(question));
                layoutCorrectAnswer.setVisibility(View.VISIBLE);
            }
        }

        // ------------------------------
        // FIXED SAFE FORMAT FUNCTIONS
        // ------------------------------

        private String formatStudentAnswer(Question question, StudentAnswer studentAnswer) {

            if (studentAnswer == null) return "Aucune réponse";

            switch (question.getType()) {

                case MULTIPLE_CHOICE:
                    List<String> selected = studentAnswer.getSelectedAnswerIds();
                    if (selected == null || selected.isEmpty()) {
                        return "Aucune réponse";
                    }

                    StringBuilder sb = new StringBuilder();
                    for (String answerId : selected) {
                        if (answerId == null) continue;

                        for (Answer answer : question.getAnswers()) {
                            if (answer != null && answer.getId() != null &&
                                    answer.getId().equals(answerId)) {

                                if (sb.length() > 0) sb.append(", ");
                                sb.append(answer.getText());
                                break;
                            }
                        }
                    }
                    return sb.length() > 0 ? sb.toString() : "Aucune réponse";


                case TRUE_FALSE:
                case SHORT_ANSWER:
                    String txt = studentAnswer.getTextAnswer();
                    return (txt != null && !txt.trim().isEmpty())
                            ? txt
                            : "Aucune réponse";

                default:
                    return "N/A";
            }
        }

        private String formatCorrectAnswer(Question question) {

            switch (question.getType()) {

                case MULTIPLE_CHOICE:
                    List<Answer> correct = question.getCorrectAnswers();
                    if (correct == null || correct.isEmpty()) return "Aucune";

                    StringBuilder sb = new StringBuilder();
                    for (Answer a : correct) {
                        if (a == null) continue;
                        if (sb.length() > 0) sb.append(", ");
                        sb.append(a.getText());
                    }
                    return sb.length() > 0 ? sb.toString() : "Aucune";

                case TRUE_FALSE:
                case SHORT_ANSWER:
                    return question.getCorrectAnswer() != null
                            ? question.getCorrectAnswer()
                            : "Aucune";


                default:
                    return "N/A";
            }
        }
    }
}
