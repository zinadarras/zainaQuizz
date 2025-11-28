package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private RadioGroup rgUserType;
    private Button btnContinue;

    private static final String DEMO_COURSE_ID = "COURSE_001";
    private static final String DEMO_TEACHER_ID = "TEACHER_001";
    private static final String DEMO_STUDENT_ID = "STUDENT_001";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupListeners();

        // 🔥 Load demo data automatically
        loadDemoDataIfNeeded();
    }

    private void initViews() {
        rgUserType = findViewById(R.id.rgUserType);
        btnContinue = findViewById(R.id.btnContinue);
    }

    private void setupListeners() {
        btnContinue.setOnClickListener(v -> {
            int selectedId = rgUserType.getCheckedRadioButtonId();

            if (selectedId == -1) {
                Toast.makeText(this, "Veuillez sélectionner un type d'utilisateur", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedId == R.id.rbTeacher) {
                openTeacherInterface();
            } else if (selectedId == R.id.rbStudent) {
                openStudentInterface();
            }
        });
    }

    private void openTeacherInterface() {
        Intent intent = new Intent(this, ManageQuizzesActivity.class);
        intent.putExtra("courseId", DEMO_COURSE_ID);
        intent.putExtra("teacherId", DEMO_TEACHER_ID);
        startActivity(intent);
    }

    private void openStudentInterface() {
        Intent intent = new Intent(this, AvailableQuizzesActivity.class);
        intent.putExtra("courseId", DEMO_COURSE_ID);
        intent.putExtra("studentId", DEMO_STUDENT_ID);
        startActivity(intent);
    }

    //  Automatically loads demo data once using SQLite
    private void loadDemoDataIfNeeded() {
        QuizManager manager = QuizManager.getInstance();


        createDemoData();
        Toast.makeText(this, "Données chargées automatiquement ✔️", Toast.LENGTH_SHORT).show();
    }

    // Same createDemoData method you already wrote
    private void createDemoData() {
        QuizManager manager = QuizManager.getInstance();

        // QUIZ 1 ----------------------------------------------------
        Quiz demoQuiz = new Quiz(
                null,
                "Quiz de Démonstration - Java",
                "Testez vos connaissances en programmation Java",
                DEMO_COURSE_ID,
                DEMO_TEACHER_ID
        );

        demoQuiz.setDuration(30);
        demoQuiz.setActive(true);
        manager.createQuiz(demoQuiz);

        Question q1 = new Question(null,
                "Quelle est la méthode principale pour démarrer une application Java ?",
                Question.QuestionType.MULTIPLE_CHOICE,
                2);

        q1.addAnswer(new Answer(null, "main()", true));
        q1.addAnswer(new Answer(null, "start()", false));
        q1.addAnswer(new Answer(null, "run()", false));
        q1.addAnswer(new Answer(null, "init()", false));
        q1.setExplanation("La méthode main() est le point d'entrée de toute application Java.");
        manager.addQuestionToQuiz(demoQuiz.getId(), q1);

        Question q2 = new Question(null,
                "Java est un langage de programmation orienté objet.",
                Question.QuestionType.TRUE_FALSE,
                1
        );
        q2.setCorrectAnswer("Vrai");
        q2.setExplanation("Java est effectivement un langage orienté objet.");
        manager.addQuestionToQuiz(demoQuiz.getId(), q2);

        Question q3 = new Question(null,
                "Quels sont les principes de la POO ? (plusieurs réponses possibles)",
                Question.QuestionType.MULTIPLE_CHOICE,
                3
        );
        q3.addAnswer(new Answer(null, "Encapsulation", true));
        q3.addAnswer(new Answer(null, "Héritage", true));
        q3.addAnswer(new Answer(null, "Polymorphisme", true));
        q3.addAnswer(new Answer(null, "Compilation", false));
        q3.setExplanation("Les 4 principes de la POO sont : Encapsulation, Héritage, Polymorphisme et Abstraction.");
        manager.addQuestionToQuiz(demoQuiz.getId(), q3);

        Question q4 = new Question(null,
                "Quel mot-clé est utilisé pour créer une nouvelle instance d'une classe ?",
                Question.QuestionType.SHORT_ANSWER,
                2
        );
        q4.setCorrectAnswer("new");
        q4.setExplanation("Le mot-clé 'new' est utilisé pour instancier une classe en Java.");
        manager.addQuestionToQuiz(demoQuiz.getId(), q4);

        // QUIZ 2 ----------------------------------------------------
        Quiz quiz2 = new Quiz(
                null,
                "Quiz Android - Niveau Débutant",
                "Évaluez vos connaissances de base en développement Android",
                DEMO_COURSE_ID,
                DEMO_TEACHER_ID
        );
        quiz2.setDuration(20);
        quiz2.setActive(true);
        manager.createQuiz(quiz2);

        Question qa1 = new Question(null,
                "Quelle est l'activité principale d'une application Android ?",
                Question.QuestionType.MULTIPLE_CHOICE,
                2
        );
        qa1.addAnswer(new Answer(null, "MainActivity", true));
        qa1.addAnswer(new Answer(null, "StartActivity", false));
        qa1.addAnswer(new Answer(null, "RootActivity", false));
        qa1.addAnswer(new Answer(null, "LaunchActivity", false));
        manager.addQuestionToQuiz(quiz2.getId(), qa1);

        Question qa2 = new Question(null,
                "Android Studio est l'IDE officiel pour le développement Android.",
                Question.QuestionType.TRUE_FALSE,
                1
        );
        qa2.setCorrectAnswer("Vrai");
        manager.addQuestionToQuiz(quiz2.getId(), qa2);

        Question qa3 = new Question(null,
                "Quel fichier XML définit l'interface utilisateur d'une Activity ?",
                Question.QuestionType.SHORT_ANSWER,
                2
        );
        qa3.setCorrectAnswer("layout");
        qa3.setExplanation("Les fichiers layout XML définissent l'interface utilisateur.");
        manager.addQuestionToQuiz(quiz2.getId(), qa3);
    }
}
