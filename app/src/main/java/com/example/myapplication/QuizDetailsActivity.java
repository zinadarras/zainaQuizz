package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class QuizDetailsActivity extends AppCompatActivity {
    private TextView tvTitle, tvDescription, tvDuration, tvTotalPoints, tvQuestionCount;
    private TextView tvStartDate, tvEndDate, tvStatus;
    private RecyclerView recyclerViewQuestions;
    private Button btnEdit, btnViewStats;

    private String quizId;
    private Quiz quiz;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_details);

        quizId = getIntent().getStringExtra("quizId");
        quiz = QuizManager.getInstance().getQuiz(quizId);

        if (quiz == null) {
            Toast.makeText(this, "Quiz introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadQuizDetails();
        setupListeners();
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tvQuizTitle);
        tvDescription = findViewById(R.id.tvQuizDescription);
        tvDuration = findViewById(R.id.tvQuizDuration);
        tvTotalPoints = findViewById(R.id.tvTotalPoints);
        tvQuestionCount = findViewById(R.id.tvQuestionCount);
        tvStartDate = findViewById(R.id.tvStartDate);
        tvEndDate = findViewById(R.id.tvEndDate);
        tvStatus = findViewById(R.id.tvStatus);
        recyclerViewQuestions = findViewById(R.id.recyclerViewQuestions);
        btnEdit = findViewById(R.id.btnEdit);
        btnViewStats = findViewById(R.id.btnViewStats);

        recyclerViewQuestions.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadQuizDetails() {
        tvTitle.setText(quiz.getTitle());
        tvDescription.setText(quiz.getDescription());
        tvDuration.setText(quiz.getDuration() + " minutes");
        tvTotalPoints.setText(quiz.getTotalPoints() + " points");
        tvQuestionCount.setText(quiz.getQuestions().size() + " questions");

        if (quiz.getStartDate() != null) {
            tvStartDate.setText("Début: " + dateFormat.format(quiz.getStartDate()));
        } else {
            tvStartDate.setText("Début: Non défini");
        }

        if (quiz.getEndDate() != null) {
            tvEndDate.setText("Fin: " + dateFormat.format(quiz.getEndDate()));
        } else {
            tvEndDate.setText("Fin: Non défini");
        }

        String status = quiz.isActive() ? "Actif" : "Inactif";
        tvStatus.setText(status);
        tvStatus.setTextColor(quiz.isActive() ?
                getResources().getColor(android.R.color.holo_green_dark) :
                getResources().getColor(android.R.color.holo_red_dark));

        // Load questions
        QuestionDetailsAdapter adapter = new QuestionDetailsAdapter(quiz.getQuestions());
        recyclerViewQuestions.setAdapter(adapter);
    }

    private void setupListeners() {
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditQuizActivity.class);
            intent.putExtra("quizId", quizId);
            startActivity(intent);
        });

        btnViewStats.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizStatisticsActivity.class);
            intent.putExtra("quizId", quizId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        quiz = QuizManager.getInstance().getQuiz(quizId);
        if (quiz != null) {
            loadQuizDetails();
        }
    }

    private class QuestionDetailsAdapter extends RecyclerView.Adapter<QuestionDetailsViewHolder> {
        private List<Question> questions;

        public QuestionDetailsAdapter(List<Question> questions) {
            this.questions = questions;
        }

        @Override
        public QuestionDetailsViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            android.view.View view = android.view.LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_question_details, parent, false);
            return new QuestionDetailsViewHolder(view);
        }

        @Override
        public void onBindViewHolder(QuestionDetailsViewHolder holder, int position) {
            Question question = questions.get(position);
            holder.bind(question, position + 1);
        }

        @Override
        public int getItemCount() {
            return questions.size();
        }
    }

    private class QuestionDetailsViewHolder extends RecyclerView.ViewHolder {
        TextView tvQuestionNumber, tvQuestion, tvType, tvPoints;
        LinearLayout layoutAnswers;

        public QuestionDetailsViewHolder(android.view.View itemView) {
            super(itemView);
            tvQuestionNumber = itemView.findViewById(R.id.tvQuestionNumber);
            tvQuestion = itemView.findViewById(R.id.tvQuestionText);
            tvType = itemView.findViewById(R.id.tvQuestionType);
            tvPoints = itemView.findViewById(R.id.tvQuestionPoints);
            layoutAnswers = itemView.findViewById(R.id.layoutAnswers);
        }

        public void bind(Question question, int number) {
            tvQuestionNumber.setText("Question " + number);
            tvQuestion.setText(question.getQuestionText());
            tvType.setText("Type: " + getTypeString(question.getType()));
            tvPoints.setText(question.getPoints() + " points");

            layoutAnswers.removeAllViews();

            switch (question.getType()) {
                case MULTIPLE_CHOICE:
                    for (Answer answer : question.getAnswers()) {
                        TextView tv = new TextView(itemView.getContext());
                        String prefix = answer.isCorrect() ? "✓ " : "  ";
                        tv.setText(prefix + answer.getText());
                        tv.setTextColor(answer.isCorrect() ?
                                getResources().getColor(android.R.color.holo_green_dark) :
                                getResources().getColor(android.R.color.black));
                        tv.setPadding(8, 4, 8, 4);
                        layoutAnswers.addView(tv);
                    }
                    break;

                case TRUE_FALSE:
                case SHORT_ANSWER:
                    TextView tv = new TextView(itemView.getContext());
                    tv.setText("Réponse: " + question.getCorrectAnswer());
                    tv.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                    tv.setPadding(8, 4, 8, 4);
                    layoutAnswers.addView(tv);
                    break;
            }
        }

        private String getTypeString(Question.QuestionType type) {
            switch (type) {
                case MULTIPLE_CHOICE: return "QCM";
                case TRUE_FALSE: return "Vrai/Faux";
                case SHORT_ANSWER: return "Réponse courte";
                default: return "Inconnu";
            }
        }
    }
}