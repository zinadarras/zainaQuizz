package com.example.myapplication;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class CreateQuizActivity extends AppCompatActivity {
    private EditText etTitle, etDescription, etDuration;
    private TextView tvStartDate, tvEndDate;
    private Switch switchActive;
    private Button btnSelectStartDate, btnSelectEndDate, btnCreateQuiz, btnAddQuestions;

    private String courseId;
    private String teacherId;
    private Date startDate, endDate;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
    private Quiz currentQuiz;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_quiz);

        courseId = getIntent().getStringExtra("courseId");
        teacherId = getIntent().getStringExtra("teacherId");

        initViews();
        setupListeners();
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
        btnCreateQuiz = findViewById(R.id.btnCreateQuiz);
        btnAddQuestions = findViewById(R.id.btnAddQuestions);

        switchActive.setChecked(true);
        btnAddQuestions.setEnabled(false);
    }

    private void setupListeners() {
        btnSelectStartDate.setOnClickListener(v -> showDateTimePicker(true));
        btnSelectEndDate.setOnClickListener(v -> showDateTimePicker(false));
        btnCreateQuiz.setOnClickListener(v -> createQuiz());
        btnAddQuestions.setOnClickListener(v -> openAddQuestionsActivity());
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

    private void createQuiz() {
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

        currentQuiz = new Quiz(null, title, description, courseId, teacherId);
        currentQuiz.setDuration(duration);
        currentQuiz.setStartDate(startDate);
        currentQuiz.setEndDate(endDate);
        currentQuiz.setActive(switchActive.isChecked());

        QuizManager.getInstance().createQuiz(currentQuiz);

        Toast.makeText(this, "Quiz créé avec succès", Toast.LENGTH_SHORT).show();

        btnCreateQuiz.setEnabled(false);
        btnAddQuestions.setEnabled(true);
    }

    private void openAddQuestionsActivity() {
        Intent intent = new Intent(this, AddQuestionActivity.class);
        intent.putExtra("quizId", currentQuiz.getId());
        startActivity(intent);
        finish();
    }
}