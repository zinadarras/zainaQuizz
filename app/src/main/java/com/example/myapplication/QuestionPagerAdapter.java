package com.example.myapplication;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class QuestionPagerAdapter extends RecyclerView.Adapter<QuestionPagerAdapter.QuestionViewHolder> {
    private Context context;
    private List<Question> questions;
    private QuizAttempt attempt;

    public QuestionPagerAdapter(Context context, List<Question> questions, QuizAttempt attempt) {
        this.context = context;
        this.questions = questions;
        this.attempt = attempt;
    }

    @Override
    public QuestionViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_question, parent, false);
        return new QuestionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(QuestionViewHolder holder, int position) {
        Question question = questions.get(position);
        holder.bind(question);
    }

    @Override
    public int getItemCount() {
        return questions.size();
    }

    public void saveAllAnswers() {
        // Les réponses sont déjà sauvegardées au fur et à mesure
    }

    class QuestionViewHolder extends RecyclerView.ViewHolder {
        TextView tvQuestion, tvPoints;
        RadioGroup rgAnswers;
        LinearLayout layoutCheckboxes;
        EditText etAnswer;
        View layoutMultipleChoice, layoutTrueFalse, layoutShortAnswer;

        public QuestionViewHolder(View itemView) {
            super(itemView);
            tvQuestion = itemView.findViewById(R.id.tvQuestionText);
            tvPoints = itemView.findViewById(R.id.tvQuestionPoints);
            rgAnswers = itemView.findViewById(R.id.rgAnswers);
            layoutCheckboxes = itemView.findViewById(R.id.layoutCheckboxes);
            etAnswer = itemView.findViewById(R.id.etAnswerText);
            layoutMultipleChoice = itemView.findViewById(R.id.layoutMultipleChoice);
            layoutTrueFalse = itemView.findViewById(R.id.layoutTrueFalse);
            layoutShortAnswer = itemView.findViewById(R.id.layoutShortAnswer);
        }

        public void bind(Question question) {
            tvQuestion.setText(question.getQuestionText());
            tvPoints.setText(question.getPoints() + " points");

            // Masquer tous les layouts
            layoutMultipleChoice.setVisibility(View.GONE);
            layoutTrueFalse.setVisibility(View.GONE);
            layoutShortAnswer.setVisibility(View.GONE);

            switch (question.getType()) {
                case MULTIPLE_CHOICE:
                    setupMultipleChoice(question);
                    break;
                case TRUE_FALSE:
                    setupTrueFalse(question);
                    break;
                case SHORT_ANSWER:
                    setupShortAnswer(question);
                    break;
            }
        }

        private void setupMultipleChoice(Question question) {
            List<Answer> correctAnswers = question.getCorrectAnswers();
            boolean isMultiSelect = correctAnswers.size() > 1;

            if (isMultiSelect) {
                layoutCheckboxes.setVisibility(View.VISIBLE);
                layoutCheckboxes.removeAllViews();

                // Créer le StudentAnswer une seule fois
                StudentAnswer studentAnswer = attempt.getStudentAnswers().get(question.getId());
                if (studentAnswer == null) {
                    studentAnswer = new StudentAnswer(question.getId());
                    attempt.addStudentAnswer(question.getId(), studentAnswer);
                }

                final StudentAnswer finalStudentAnswer = studentAnswer;

                for (Answer answer : question.getAnswers()) {
                    CheckBox cb = new CheckBox(context);
                    cb.setText(answer.getText());
                    cb.setTag(answer.getId());

                    cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                        if (isChecked) {
                            finalStudentAnswer.addSelectedAnswerId(answer.getId());
                        } else {
                            finalStudentAnswer.removeSelectedAnswerId(answer.getId());
                        }
                    });

                    layoutCheckboxes.addView(cb);
                }
            } else {
                rgAnswers.setVisibility(View.VISIBLE);
                rgAnswers.removeAllViews();

                // Générer des IDs uniques pour chaque RadioButton
                int idCounter = View.generateViewId();
                for (Answer answer : question.getAnswers()) {
                    RadioButton rb = new RadioButton(context);
                    rb.setId(idCounter++);
                    rb.setText(answer.getText());
                    rb.setTag(answer.getId());
                    rgAnswers.addView(rb);
                }

                rgAnswers.setOnCheckedChangeListener((group, checkedId) -> {
                    RadioButton selected = group.findViewById(checkedId);
                    if (selected != null) {
                        // Récupérer ou créer le StudentAnswer
                        StudentAnswer studentAnswer = attempt.getStudentAnswers().get(question.getId());
                        if (studentAnswer == null) {
                            studentAnswer = new StudentAnswer(question.getId());
                            attempt.addStudentAnswer(question.getId(), studentAnswer);
                        }

                        // Effacer les réponses précédentes et ajouter la nouvelle
                        studentAnswer.getSelectedAnswerIds().clear();
                        studentAnswer.addSelectedAnswerId((String) selected.getTag());
                    }
                });
            }

            layoutMultipleChoice.setVisibility(View.VISIBLE);
        }

        private void setupTrueFalse(Question question) {
            RadioGroup rg = itemView.findViewById(R.id.rgTrueFalse);
            rg.removeAllViews();

            RadioButton rbTrue = new RadioButton(context);
            rbTrue.setText("Vrai");
            rbTrue.setId(View.generateViewId());
            rg.addView(rbTrue);

            RadioButton rbFalse = new RadioButton(context);
            rbFalse.setText("Faux");
            rbFalse.setId(View.generateViewId());
            rg.addView(rbFalse);

            rg.setOnCheckedChangeListener((group, checkedId) -> {
                RadioButton selected = group.findViewById(checkedId);
                if (selected != null) {
                    StudentAnswer studentAnswer = new StudentAnswer(question.getId());
                    studentAnswer.setTextAnswer(selected.getText().toString());
                    attempt.addStudentAnswer(question.getId(), studentAnswer);
                }
            });

            layoutTrueFalse.setVisibility(View.VISIBLE);
        }

        private void setupShortAnswer(Question question) {
            EditText et = itemView.findViewById(R.id.etShortAnswer);
            et.addTextChangedListener(new android.text.TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {}

                @Override
                public void afterTextChanged(android.text.Editable s) {
                    StudentAnswer studentAnswer = new StudentAnswer(question.getId());
                    studentAnswer.setTextAnswer(s.toString());
                    attempt.addStudentAnswer(question.getId(), studentAnswer);
                }
            });

            layoutShortAnswer.setVisibility(View.VISIBLE);
        }

    }
}