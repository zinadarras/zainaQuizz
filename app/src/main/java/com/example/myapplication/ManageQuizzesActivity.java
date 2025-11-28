package com.example.myapplication;
import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.Quiz;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ManageQuizzesActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private QuizAdapter adapter;
    private Button btnCreateQuiz;
    private String courseId;
    private String teacherId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_quizzes);

        courseId = getIntent().getStringExtra("courseId");
        teacherId = getIntent().getStringExtra("teacherId");

        recyclerView = findViewById(R.id.recyclerViewQuizzes);
        btnCreateQuiz = findViewById(R.id.btnCreateQuiz);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnCreateQuiz.setOnClickListener(v -> {
            Intent intent = new Intent(this, CreateQuizActivity.class);
            intent.putExtra("courseId", courseId);
            intent.putExtra("teacherId", teacherId);
            startActivity(intent);
        });

        loadQuizzes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadQuizzes();
    }

    private void loadQuizzes() {
        List<Quiz> quizzes = QuizManager.getInstance().getQuizzesByCourse(courseId);
        adapter = new QuizAdapter(quizzes);
        recyclerView.setAdapter(adapter);
    }

    private class QuizAdapter extends RecyclerView.Adapter<QuizViewHolder> {
        private List<Quiz> quizzes;
        private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        public QuizAdapter(List<Quiz> quizzes) {
            this.quizzes = quizzes;
        }

        @Override
        public QuizViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_quiz_teacher, parent, false);
            return new QuizViewHolder(view);
        }

        @Override
        public void onBindViewHolder(QuizViewHolder holder, int position) {
            Quiz quiz = quizzes.get(position);
            holder.tvTitle.setText(quiz.getTitle());
            holder.tvDescription.setText(quiz.getDescription());
            holder.tvQuestions.setText(quiz.getQuestions().size() + " questions");
            holder.tvPoints.setText(quiz.getTotalPoints() + " points");

            String status = quiz.isActive() ? "Actif" : "Inactif";
            holder.tvStatus.setText(status);
            holder.tvStatus.setTextColor(quiz.isActive() ?
                    getResources().getColor(android.R.color.holo_green_dark) :
                    getResources().getColor(android.R.color.holo_red_dark));

            holder.btnEdit.setOnClickListener(v -> editQuiz(quiz));
            holder.btnDelete.setOnClickListener(v -> confirmDeleteQuiz(quiz));
            holder.btnViewStats.setOnClickListener(v -> viewStatistics(quiz));

            holder.itemView.setOnClickListener(v -> viewQuizDetails(quiz));
        }

        @Override
        public int getItemCount() {
            return quizzes.size();
        }
    }

    private static class QuizViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvQuestions, tvPoints, tvStatus;
        ImageButton btnEdit, btnDelete, btnViewStats;

        public QuizViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvQuizTitle);
            tvDescription = itemView.findViewById(R.id.tvQuizDescription);
            tvQuestions = itemView.findViewById(R.id.tvQuestionCount);
            tvPoints = itemView.findViewById(R.id.tvTotalPoints);
            tvStatus = itemView.findViewById(R.id.tvQuizStatus);
            btnEdit = itemView.findViewById(R.id.btnEditQuiz);
            btnDelete = itemView.findViewById(R.id.btnDeleteQuiz);
            btnViewStats = itemView.findViewById(R.id.btnViewStats);
        }
    }

    private void editQuiz(Quiz quiz) {
        Intent intent = new Intent(this, EditQuizActivity.class);
        intent.putExtra("quizId", quiz.getId());
        startActivity(intent);
    }

    private void confirmDeleteQuiz(Quiz quiz) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer le quiz")
                .setMessage("Êtes-vous sûr de vouloir supprimer ce quiz ? Cette action est irréversible.")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    QuizManager.getInstance().deleteQuiz(quiz.getId());
                    Toast.makeText(this, "Quiz supprimé", Toast.LENGTH_SHORT).show();
                    loadQuizzes();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void viewStatistics(Quiz quiz) {
        Intent intent = new Intent(this, QuizStatisticsActivity.class);
        intent.putExtra("quizId", quiz.getId());
        startActivity(intent);
    }

    private void viewQuizDetails(Quiz quiz) {
        Intent intent = new Intent(this, QuizDetailsActivity.class);
        intent.putExtra("quizId", quiz.getId());
        startActivity(intent);
    }
}
