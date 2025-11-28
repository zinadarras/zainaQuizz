package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import java.util.List;

public class TakeQuizActivity extends AppCompatActivity {
    private ViewPager2 viewPager;
    private TextView tvTimer, tvProgress;
    private Button btnPrevious, btnNext, btnSubmit;

    private Quiz quiz;
    private QuizAttempt attempt;
    private QuestionPagerAdapter adapter;
    private CountDownTimer timer;
    private long remainingTimeMillis;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_take_quiz);

        String quizId = getIntent().getStringExtra("quizId");
        String studentId = getIntent().getStringExtra("studentId");

        quiz = QuizManager.getInstance().getQuiz(quizId);
        if (quiz == null) {
            Toast.makeText(this, "Quiz introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        attempt = QuizManager.getInstance().startQuizAttempt(quizId, studentId);

        initViews();
        setupViewPager();
        startTimer();
    }

    private void initViews() {
        viewPager = findViewById(R.id.viewPagerQuestions);
        tvTimer = findViewById(R.id.tvTimer);
        tvProgress = findViewById(R.id.tvProgress);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);
        btnSubmit = findViewById(R.id.btnSubmit);

        btnPrevious.setOnClickListener(v -> {
            int current = viewPager.getCurrentItem();
            if (current > 0) {
                viewPager.setCurrentItem(current - 1);
            }
        });

        btnNext.setOnClickListener(v -> {
            int current = viewPager.getCurrentItem();
            if (current < quiz.getQuestions().size() - 1) {
                viewPager.setCurrentItem(current + 1);
            }
        });

        btnSubmit.setOnClickListener(v -> confirmSubmit());
    }

    private void setupViewPager() {
        adapter = new QuestionPagerAdapter(this, quiz.getQuestions(), attempt);
        viewPager.setAdapter(adapter);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateProgress(position);
                updateNavigationButtons(position);
            }
        });

        updateProgress(0);
        updateNavigationButtons(0);
    }

    private void updateProgress(int position) {
        tvProgress.setText("Question " + (position + 1) + " / " + quiz.getQuestions().size());
    }

    private void updateNavigationButtons(int position) {
        btnPrevious.setEnabled(position > 0);
        btnNext.setEnabled(position < quiz.getQuestions().size() - 1);
        btnSubmit.setVisibility(position == quiz.getQuestions().size() - 1 ? View.VISIBLE : View.GONE);
    }

    private void startTimer() {
        remainingTimeMillis = quiz.getDuration() * 60 * 1000L;

        timer = new CountDownTimer(remainingTimeMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingTimeMillis = millisUntilFinished;
                updateTimerDisplay(millisUntilFinished);
            }

            @Override
            public void onFinish() {
                Toast.makeText(TakeQuizActivity.this, "Temps écoulé !", Toast.LENGTH_SHORT).show();
                submitQuiz();
            }
        }.start();
    }

    private void updateTimerDisplay(long millis) {
        int minutes = (int) (millis / 1000) / 60;
        int seconds = (int) (millis / 1000) % 60;
        tvTimer.setText(String.format("%02d:%02d", minutes, seconds));

        // Afficher en rouge si moins de 5 minutes
        if (minutes < 5) {
            tvTimer.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        }
    }

    private void confirmSubmit() {
        new AlertDialog.Builder(this)
                .setTitle("Soumettre le quiz")
                .setMessage("Êtes-vous sûr de vouloir soumettre vos réponses ? Vous ne pourrez plus les modifier.")
                .setPositiveButton("Soumettre", (dialog, which) -> submitQuiz())
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void submitQuiz() {
        if (timer != null) {
            timer.cancel();
        }

        // Sauvegarder toutes les réponses depuis l'adaptateur
        adapter.saveAllAnswers();

        // Soumettre le quiz pour correction automatique
        QuizAttempt completedAttempt = QuizManager.getInstance().submitQuiz(attempt.getId());

        // Afficher les résultats
        Intent intent = new Intent(this, QuizResultActivity.class);
        intent.putExtra("attemptId", completedAttempt.getId());
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }
    }

    @Override
    public void onBackPressed() {
        new AlertDialog.Builder(this)
                .setTitle("Quitter le quiz")
                .setMessage("Si vous quittez maintenant, votre progression sera perdue. Êtes-vous sûr ?")
                .setPositiveButton("Quitter", (dialog, which) -> {
                    super.onBackPressed();
                })
                .setNegativeButton("Continuer", null)
                .show();
    }
}