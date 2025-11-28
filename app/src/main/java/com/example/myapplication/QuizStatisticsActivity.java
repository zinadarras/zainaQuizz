package com.example.myapplication;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class QuizStatisticsActivity extends AppCompatActivity {
    private TextView tvQuizTitle, tvTotalAttempts, tvAverageScore, tvHighestScore, tvLowestScore;
    private RecyclerView recyclerView;

    private String quizId;
    private Quiz quiz;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_statistics);

        quizId = getIntent().getStringExtra("quizId");
        quiz = QuizManager.getInstance().getQuiz(quizId);

        if (quiz == null) {
            Toast.makeText(this, "Quiz introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadStatistics();
        loadAttempts();
    }

    private void initViews() {
        tvQuizTitle = findViewById(R.id.tvQuizTitle);
        tvTotalAttempts = findViewById(R.id.tvTotalAttempts);
        tvAverageScore = findViewById(R.id.tvAverageScore);
        tvHighestScore = findViewById(R.id.tvHighestScore);
        tvLowestScore = findViewById(R.id.tvLowestScore);
        recyclerView = findViewById(R.id.recyclerViewAttempts);

        tvQuizTitle.setText(quiz.getTitle());
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadStatistics() {
        QuizStatistics stats = QuizManager.getInstance().getQuizStatistics(quizId);
        DecimalFormat df = new DecimalFormat("#.##");

        tvTotalAttempts.setText("Tentatives: " + stats.getTotalAttempts());
        tvAverageScore.setText("Moyenne: " + df.format(stats.getAverageScore()) + " / " + quiz.getTotalPoints());
        tvHighestScore.setText("Meilleur: " + stats.getHighestScore() + " / " + quiz.getTotalPoints());

        if (stats.getLowestScore() > 0) {
            tvLowestScore.setText("Plus bas: " + stats.getLowestScore() + " / " + quiz.getTotalPoints());
        } else {
            tvLowestScore.setText("Plus bas: N/A");
        }
    }

    private void loadAttempts() {
        List<QuizAttempt> attempts = QuizManager.getInstance().getQuizAttempts(quizId);
        AttemptAdapter adapter = new AttemptAdapter(attempts);
        recyclerView.setAdapter(adapter);
    }

    private class AttemptAdapter extends RecyclerView.Adapter<AttemptViewHolder> {
        private List<QuizAttempt> attempts;
        private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        private DecimalFormat df = new DecimalFormat("#.##");

        public AttemptAdapter(List<QuizAttempt> attempts) {
            this.attempts = attempts;
        }

        @Override
        public AttemptViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_attempt_stats, parent, false);
            return new AttemptViewHolder(view);
        }

        @Override
        public void onBindViewHolder(AttemptViewHolder holder, int position) {
            QuizAttempt attempt = attempts.get(position);
            holder.tvStudentId.setText("Étudiant: " + attempt.getStudentId());
            holder.tvScore.setText(attempt.getScore() + " / " + attempt.getTotalPoints() +
                    " (" + df.format(attempt.getPercentage()) + "%)");
            holder.tvDate.setText(dateFormat.format(attempt.getEndTime()));
            holder.tvDuration.setText(attempt.getDurationInMinutes() + " min");
        }

        @Override
        public int getItemCount() {
            return attempts.size();
        }
    }

    private static class AttemptViewHolder extends RecyclerView.ViewHolder {
        TextView tvStudentId, tvScore, tvDate, tvDuration;

        public AttemptViewHolder(View itemView) {
            super(itemView);
            tvStudentId = itemView.findViewById(R.id.tvStudentId);
            tvScore = itemView.findViewById(R.id.tvScore);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvDuration = itemView.findViewById(R.id.tvDuration);
        }
    }
}