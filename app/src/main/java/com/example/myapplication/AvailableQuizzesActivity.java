package com.example.myapplication;
import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class AvailableQuizzesActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private QuizListAdapter adapter;
    private String courseId;
    private String studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_available_quizzes);

        courseId = getIntent().getStringExtra("courseId");
        studentId = getIntent().getStringExtra("studentId");

        recyclerView = findViewById(R.id.recyclerViewQuizzes);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadQuizzes();
    }

    private void loadQuizzes() {
        List<Quiz> quizzes = QuizManager.getInstance().getQuizzesByCourse(courseId);
        adapter = new QuizListAdapter(quizzes);
        recyclerView.setAdapter(adapter);
    }

    private class QuizListAdapter extends RecyclerView.Adapter<QuizViewHolder> {
        private List<Quiz> quizzes;
        private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

        public QuizListAdapter(List<Quiz> quizzes) {
            this.quizzes = quizzes;
        }

        @Override
        public QuizViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_quiz_student, parent, false);
            return new QuizViewHolder(view);
        }

        @Override
        public void onBindViewHolder(QuizViewHolder holder, int position) {
            Quiz quiz = quizzes.get(position);
            holder.tvTitle.setText(quiz.getTitle());
            holder.tvDescription.setText(quiz.getDescription());
            holder.tvQuestions.setText(quiz.getQuestions().size() + " questions");
            holder.tvDuration.setText(quiz.getDuration() + " minutes");
            holder.tvPoints.setText(quiz.getTotalPoints() + " points");

            if (quiz.getEndDate() != null) {
                holder.tvDeadline.setText("Disponible jusqu'au " + dateFormat.format(quiz.getEndDate()));
                holder.tvDeadline.setVisibility(View.VISIBLE);
            } else {
                holder.tvDeadline.setVisibility(View.GONE);
            }

            boolean available = quiz.isAvailable();
            holder.btnStart.setEnabled(available);
            holder.btnStart.setText(available ? "Commencer" : "Non disponible");

            holder.btnStart.setOnClickListener(v -> {
                if (available) {
                    startQuiz(quiz);
                }
            });

            holder.itemView.setOnClickListener(v -> showQuizInfo(quiz));
        }

        @Override
        public int getItemCount() {
            return quizzes.size();
        }
    }

    private static class QuizViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvQuestions, tvDuration, tvPoints, tvDeadline;
        Button btnStart;

        public QuizViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvQuizTitle);
            tvDescription = itemView.findViewById(R.id.tvQuizDescription);
            tvQuestions = itemView.findViewById(R.id.tvQuestionCount);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            tvPoints = itemView.findViewById(R.id.tvTotalPoints);
            tvDeadline = itemView.findViewById(R.id.tvDeadline);
            btnStart = itemView.findViewById(R.id.btnStartQuiz);
        }
    }

    private void startQuiz(Quiz quiz) {
        Intent intent = new Intent(this, TakeQuizActivity.class);
        intent.putExtra("quizId", quiz.getId());
        intent.putExtra("studentId", studentId);
        startActivity(intent);
    }

    private void showQuizInfo(Quiz quiz) {
        // Afficher les détails du quiz dans un dialog
        new android.app.AlertDialog.Builder(this)
                .setTitle(quiz.getTitle())
                .setMessage(quiz.getDescription() + "\n\n" +
                        "Questions: " + quiz.getQuestions().size() + "\n" +
                        "Durée: " + quiz.getDuration() + " minutes\n" +
                        "Points totaux: " + quiz.getTotalPoints())
                .setPositiveButton("OK", null)
                .show();
    }
}