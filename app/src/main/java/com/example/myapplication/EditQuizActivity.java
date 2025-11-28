package com.example.myapplication;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EditQuizActivity extends AppCompatActivity {
    private EditText etTitle, etDescription, etDuration;
    private TextView tvStartDate, tvEndDate;
    private Switch switchActive;
    private Button btnSelectStartDate, btnSelectEndDate, btnUpdateQuiz, btnManageQuestions;
    private RecyclerView recyclerViewQuestions;

    private String quizId;
    private Quiz quiz;
    private Date startDate, endDate;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
    private QuestionListAdapter questionsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_quiz);

        quizId = getIntent().getStringExtra("quizId");
        quiz = QuizManager.getInstance().getQuiz(quizId);

        if (quiz == null) {
            Toast.makeText(this, "Quiz introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadQuizData();
        setupListeners();
        loadQuestions();
    }

    private void initViews() {
        etTitle = findViewById(R.id.etQuizTitle);
        etDescription = findViewById(R.id.etQuizDescription);
        etDuration = findViewById(R.id.etQuizDuration);
        tvStartDate = findViewById(R.id.tvStartDate);
        tvEndDate = findViewById(R.id.tvEndDate);
        switchActive = findViewById(R.id.switchActive);
        btnSelectStartDate = findViewById(R.id.btnSelectStartDate);
        btnSelectEndDate = findViewById(R.id.btnSelectEndDate);
        btnUpdateQuiz = findViewById(R.id.btnUpdateQuiz);
        btnManageQuestions = findViewById(R.id.btnManageQuestions);
        recyclerViewQuestions = findViewById(R.id.recyclerViewQuestions);

        recyclerViewQuestions.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadQuizData() {
        etTitle.setText(quiz.getTitle());
        etDescription.setText(quiz.getDescription());
        etDuration.setText(String.valueOf(quiz.getDuration()));
        switchActive.setChecked(quiz.isActive());

        if (quiz.getStartDate() != null) {
            startDate = quiz.getStartDate();
            tvStartDate.setText(dateFormat.format(startDate));
        }

        if (quiz.getEndDate() != null) {
            endDate = quiz.getEndDate();
            tvEndDate.setText(dateFormat.format(endDate));
        }
    }

    private void setupListeners() {
        btnSelectStartDate.setOnClickListener(v -> showDateTimePicker(true));
        btnSelectEndDate.setOnClickListener(v -> showDateTimePicker(false));
        btnUpdateQuiz.setOnClickListener(v -> updateQuiz());
        btnManageQuestions.setOnClickListener(v -> {
            // Intent to add questions activity
            android.content.Intent intent = new android.content.Intent(this, AddQuestionActivity.class);
            intent.putExtra("quizId", quizId);
            startActivity(intent);
        });
    }

    private void loadQuestions() {
        List<Question> questions = quiz.getQuestions();
        questionsAdapter = new QuestionListAdapter(questions);
        recyclerViewQuestions.setAdapter(questionsAdapter);
    }

    private void showDateTimePicker(boolean isStartDate) {
        Calendar calendar = Calendar.getInstance();

        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

            new TimePickerDialog(this, (timeView, hourOfDay, minute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute);

                Date selectedDate = calendar.getTime();
                if (isStartDate) {
                    startDate = selectedDate;
                    tvStartDate.setText(dateFormat.format(selectedDate));
                } else {
                    endDate = selectedDate;
                    tvEndDate.setText(dateFormat.format(selectedDate));
                }
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateQuiz() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String durationStr = etDuration.getText().toString().trim();

        if (title.isEmpty()) {
            etTitle.setError("Titre requis");
            return;
        }

        if (durationStr.isEmpty()) {
            etDuration.setError("Durée requise");
            return;
        }

        int duration = Integer.parseInt(durationStr);

        quiz.setTitle(title);
        quiz.setDescription(description);
        quiz.setDuration(duration);
        quiz.setStartDate(startDate);
        quiz.setEndDate(endDate);
        quiz.setActive(switchActive.isChecked());

        QuizManager.getInstance().updateQuiz(quiz);

        Toast.makeText(this, "Quiz mis à jour avec succès", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload questions in case they were modified
        quiz = QuizManager.getInstance().getQuiz(quizId);
        if (quiz != null) {
            loadQuestions();
        }
    }

    private class QuestionListAdapter extends RecyclerView.Adapter<QuestionViewHolder> {
        private List<Question> questions;

        public QuestionListAdapter(List<Question> questions) {
            this.questions = questions;
        }

        @Override
        public QuestionViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            android.view.View view = android.view.LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_question_edit, parent, false);
            return new QuestionViewHolder(view);
        }

        @Override
        public void onBindViewHolder(QuestionViewHolder holder, int position) {
            Question question = questions.get(position);
            holder.tvQuestion.setText(question.getQuestionText());
            holder.tvType.setText(question.getType().toString());
            holder.tvPoints.setText(question.getPoints() + " pts");

            holder.btnDelete.setOnClickListener(v -> {
                new AlertDialog.Builder(EditQuizActivity.this)
                        .setTitle("Supprimer la question")
                        .setMessage("Êtes-vous sûr ?")
                        .setPositiveButton("Supprimer", (dialog, which) -> {
                            QuizManager.getInstance().deleteQuestion(quizId, question.getId());
                            questions.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, questions.size());
                            Toast.makeText(EditQuizActivity.this, "Question supprimée", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Annuler", null)
                        .show();
            });
        }

        @Override
        public int getItemCount() {
            return questions.size();
        }
    }

    private static class QuestionViewHolder extends RecyclerView.ViewHolder {
        TextView tvQuestion, tvType, tvPoints;
        ImageButton btnDelete;

        public QuestionViewHolder(android.view.View itemView) {
            super(itemView);
            tvQuestion = itemView.findViewById(R.id.tvQuestionText);
            tvType = itemView.findViewById(R.id.tvQuestionType);
            tvPoints = itemView.findViewById(R.id.tvQuestionPoints);
            btnDelete = itemView.findViewById(R.id.btnDeleteQuestion);
        }
    }
}