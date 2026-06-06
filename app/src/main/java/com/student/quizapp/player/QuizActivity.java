package com.student.quizapp.player;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.student.quizapp.R;
import com.student.quizapp.models.Question;
import com.student.quizapp.models.Tournament;

public class QuizActivity extends AppCompatActivity {

    private TextView tvProgress, tvQuestion, tvFeedback;
    private Button btnA, btnB, btnC, btnD;
    private ProgressBar progressBar;
    private View loadingOverlay;

    private FirebaseFirestore db;
    private String userId, tournamentId;

    private List<Question> questions = new ArrayList<>();
    private int currentIndex = 0;
    private int score = 0;
    private boolean answerSelected = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        if (getSupportActionBar() != null) getSupportActionBar().setTitle("Quiz");

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        tournamentId = getIntent().getStringExtra("tournamentId");

        tvProgress = findViewById(R.id.tvProgress);
        tvQuestion = findViewById(R.id.tvQuestion);
        tvFeedback = findViewById(R.id.tvFeedback);
        btnA = findViewById(R.id.btnA);
        btnB = findViewById(R.id.btnB);
        btnC = findViewById(R.id.btnC);
        btnD = findViewById(R.id.btnD);
        progressBar = findViewById(R.id.progressBar);
        loadingOverlay = findViewById(R.id.loadingOverlay);

        loadTournamentQuestions();
    }

    private void loadTournamentQuestions() {
        loadingOverlay.setVisibility(View.VISIBLE);

        db.collection("tournaments").document(tournamentId).get()
                .addOnSuccessListener(doc -> {
                    Tournament t = doc.toObject(Tournament.class);
                    if (t != null && t.getQuestions() != null) {
                        questions = t.getQuestions();
                        loadingOverlay.setVisibility(View.GONE);
                        showQuestion();
                    } else {
                        Toast.makeText(this, "No questions found for this tournament", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load questions", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    private void showQuestion() {
        if (currentIndex >= questions.size()) {
            saveParticipationAndFinish();
            return;
        }

        answerSelected = false;
        tvFeedback.setVisibility(View.GONE);

        Question q = questions.get(currentIndex);
        tvProgress.setText("Question " + (currentIndex + 1) + " / " + questions.size());
        tvQuestion.setText(q.getQuestion());

        progressBar.setMax(questions.size());
        progressBar.setProgress(currentIndex + 1);

        List<String> answers = q.getAllAnswers();
        setButtonsEnabled(true);

        Button[] buttons = {btnA, btnB, btnC, btnD};
        for (int i = 0; i < buttons.length; i++) {
            if (i < answers.size()) {
                buttons[i].setVisibility(View.VISIBLE);
                buttons[i].setText(answers.get(i));
                final String answer = answers.get(i);
                buttons[i].setOnClickListener(v -> handleAnswer(answer, q.getCorrectAnswer()));
            } else {
                buttons[i].setVisibility(View.GONE);
            }
        }
    }

    private void handleAnswer(String selected, String correct) {
        if (answerSelected) return;
        answerSelected = true;

        setButtonsEnabled(false);

        boolean isCorrect = selected.equals(correct);

        Button[] buttons = {btnA, btnB, btnC, btnD};
        for (Button btn : buttons) {
            if (btn.getVisibility() == View.VISIBLE) {
                if (btn.getText().toString().equals(correct)) {
                    btn.setBackgroundColor(Color.parseColor("#4CAF50"));
                    btn.setTextColor(Color.WHITE);
                }
                if (btn.getText().toString().equals(selected) && !isCorrect) {
                    btn.setBackgroundColor(Color.parseColor("#F44336"));
                    btn.setTextColor(Color.WHITE);
                }
            }
        }

        tvFeedback.setVisibility(View.VISIBLE);
        if (isCorrect) {
            tvFeedback.setText("✓ Correct!");
            tvFeedback.setTextColor(Color.parseColor("#4CAF50"));
            score++;
        } else {
            tvFeedback.setText("✗ Wrong! Correct answer: " + correct);
            tvFeedback.setTextColor(Color.parseColor("#F44336"));
        }

        new Handler().postDelayed(() -> {
            currentIndex++;
            showQuestion();
        }, 2000);
    }

    private void resetButtonStyles() {
        int defaultBg = Color.parseColor("#1976D2");
        Button[] buttons = {btnA, btnB, btnC, btnD};
        for (Button btn : buttons) {
            btn.setBackgroundColor(defaultBg);
            btn.setTextColor(Color.WHITE);
        }
    }

    private void setButtonsEnabled(boolean enabled) {
        Button[] buttons = {btnA, btnB, btnC, btnD};
        for (Button btn : buttons) btn.setEnabled(enabled);
        if (enabled) resetButtonStyles();
    }

    private void saveParticipationAndFinish() {
        loadingOverlay.setVisibility(View.VISIBLE);

        Map<String, Object> participation = new HashMap<>();
        participation.put("userId", userId);
        participation.put("tournamentId", tournamentId);
        participation.put("score", score);
        participation.put("totalQuestions", questions.size());
        participation.put("completed", true);
        participation.put("participatedAt", com.google.firebase.Timestamp.now());

        db.collection("participations").add(participation)
                .addOnSuccessListener(ref -> {
                    loadingOverlay.setVisibility(View.GONE);
                    Intent intent = new Intent(this, ResultActivity.class);
                    intent.putExtra("score", score);
                    intent.putExtra("total", questions.size());
                    intent.putExtra("tournamentId", tournamentId);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    loadingOverlay.setVisibility(View.GONE);
                    Intent intent = new Intent(this, ResultActivity.class);
                    intent.putExtra("score", score);
                    intent.putExtra("total", questions.size());
                    intent.putExtra("tournamentId", tournamentId);
                    startActivity(intent);
                    finish();
                });
    }
}