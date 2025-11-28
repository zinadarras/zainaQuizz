package com.example.myapplication;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplication.R;
import com.example.myapplication.QuizManager;
import com.example.myapplication.Answer;
import com.example.myapplication.Question;
import java.util.ArrayList;
import java.util.List;

public class AddQuestionActivity extends AppCompatActivity {
    private EditText etQuestion, etPoints, etExplanation;
    private Spinner spinnerType;
    private LinearLayout layoutAnswers, layoutTrueFalse, layoutShortAnswer;
    private Button btnAddAnswer, btnSaveQuestion;
    private RadioGroup rgTrueFalse;
    private EditText etCorrectAnswer;

    private String quizId;
    private List<AnswerInput> answerInputs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_question);

        quizId = getIntent().getStringExtra("quizId");
        answerInputs = new ArrayList<>();

        initViews();
        setupListeners();
    }

    private void initViews() {
        etQuestion = findViewById(R.id.etQuestionText);
        etPoints = findViewById(R.id.etQuestionPoints);
        etExplanation = findViewById(R.id.etExplanation);
        spinnerType = findViewById(R.id.spinnerQuestionType);
        layoutAnswers = findViewById(R.id.layoutAnswers);
        layoutTrueFalse = findViewById(R.id.layoutTrueFalse);
        layoutShortAnswer = findViewById(R.id.layoutShortAnswer);
        btnAddAnswer = findViewById(R.id.btnAddAnswer);
        btnSaveQuestion = findViewById(R.id.btnSaveQuestion);
        rgTrueFalse = findViewById(R.id.rgTrueFalse);
        etCorrectAnswer = findViewById(R.id.etCorrectAnswer);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"QCM", "Vrai/Faux", "Réponse courte"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(adapter);
    }

    private void setupListeners() {
        spinnerType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateUIForQuestionType(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnAddAnswer.setOnClickListener(v -> addAnswerInput());
        btnSaveQuestion.setOnClickListener(v -> saveQuestion());
    }

    private void updateUIForQuestionType(int position) {
        layoutAnswers.setVisibility(View.GONE);
        layoutTrueFalse.setVisibility(View.GONE);
        layoutShortAnswer.setVisibility(View.GONE);
        btnAddAnswer.setVisibility(View.GONE);

        switch (position) {
            case 0: // QCM
                layoutAnswers.setVisibility(View.VISIBLE);
                btnAddAnswer.setVisibility(View.VISIBLE);
                if (answerInputs.isEmpty()) {
                    addAnswerInput();
                    addAnswerInput();
                }
                break;
            case 1: // Vrai/Faux
                layoutTrueFalse.setVisibility(View.VISIBLE);
                break;
            case 2: // Réponse courte
                layoutShortAnswer.setVisibility(View.VISIBLE);
                break;
            case 3: // Essai
                // Pas de champs supplémentaires
                break;
        }
    }

    private void addAnswerInput() {
        View answerView = getLayoutInflater().inflate(R.layout.item_answer_input, layoutAnswers, false);
        EditText etAnswer = answerView.findViewById(R.id.etAnswerText);
        CheckBox cbCorrect = answerView.findViewById(R.id.cbCorrectAnswer);
        ImageButton btnRemove = answerView.findViewById(R.id.btnRemoveAnswer);

        AnswerInput input = new AnswerInput(answerView, etAnswer, cbCorrect);
        answerInputs.add(input);
        layoutAnswers.addView(answerView);

        btnRemove.setOnClickListener(v -> {
            layoutAnswers.removeView(answerView);
            answerInputs.remove(input);
        });
    }

    private void saveQuestion() {
        String questionText = etQuestion.getText().toString().trim();
        String pointsStr = etPoints.getText().toString().trim();
        String explanation = etExplanation.getText().toString().trim();

        if (questionText.isEmpty()) {
            etQuestion.setError("Question requise");
            return;
        }

        if (pointsStr.isEmpty()) {
            etPoints.setError("Points requis");
            return;
        }

        int points = Integer.parseInt(pointsStr);
        int typePosition = spinnerType.getSelectedItemPosition();
        Question.QuestionType type = getQuestionType(typePosition);

        Question question = new Question(null, questionText, type, points);
        question.setExplanation(explanation.isEmpty() ? null : explanation);

        switch (typePosition) {
            case 0: // QCM
                if (answerInputs.isEmpty()) {
                    Toast.makeText(this, "Ajoutez au moins une réponse", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean hasCorrect = false;
                for (AnswerInput input : answerInputs) {
                    String text = input.etAnswer.getText().toString().trim();
                    if (!text.isEmpty()) {
                        Answer answer = new Answer(null, text, input.cbCorrect.isChecked());
                        question.addAnswer(answer);
                        if (input.cbCorrect.isChecked()) {
                            hasCorrect = true;
                        }
                    }
                }

                if (!hasCorrect) {
                    Toast.makeText(this, "Sélectionnez au moins une réponse correcte", Toast.LENGTH_SHORT).show();
                    return;
                }
                break;

            case 1: // Vrai/Faux
                int selectedId = rgTrueFalse.getCheckedRadioButtonId();
                if (selectedId == -1) {
                    Toast.makeText(this, "Sélectionnez la bonne réponse", Toast.LENGTH_SHORT).show();
                    return;
                }
                RadioButton rb = findViewById(selectedId);
                question.setCorrectAnswer(rb.getText().toString());
                break;

            case 2: // Réponse courte
                String correctAnswer = etCorrectAnswer.getText().toString().trim();
                if (correctAnswer.isEmpty()) {
                    etCorrectAnswer.setError("Réponse correcte requise");
                    return;
                }
                question.setCorrectAnswer(correctAnswer);
                break;

        }

        QuizManager.getInstance().addQuestionToQuiz(quizId, question);
        Toast.makeText(this, "Question ajoutée", Toast.LENGTH_SHORT).show();
        finish();
    }

    private Question.QuestionType getQuestionType(int position) {
        switch (position) {
            case 0: return Question.QuestionType.MULTIPLE_CHOICE;
            case 1: return Question.QuestionType.TRUE_FALSE;
            case 2: return Question.QuestionType.SHORT_ANSWER;
            default: return Question.QuestionType.MULTIPLE_CHOICE;
        }
    }

    private static class AnswerInput {
        View view;
        EditText etAnswer;
        CheckBox cbCorrect;

        AnswerInput(View view, EditText etAnswer, CheckBox cbCorrect) {
            this.view = view;
            this.etAnswer = etAnswer;
            this.cbCorrect = cbCorrect;
        }
    }
}
