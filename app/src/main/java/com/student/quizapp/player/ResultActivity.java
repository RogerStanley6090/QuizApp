package com.student.quizapp.player;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

import com.student.quizapp.R;

public class ResultActivity extends AppCompatActivity {

    private TextView tvScore, tvMessage;
    private RatingBar ratingBar;
    private Button btnSubmitRating, btnDone;

    private FirebaseFirestore db;
    private String tournamentId;
    private int score, total;
    private boolean ratingSubmitted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        if (getSupportActionBar() != null) getSupportActionBar().setTitle("Quiz Complete!");

        db = FirebaseFirestore.getInstance();

        score = getIntent().getIntExtra("score", 0);
        total = getIntent().getIntExtra("total", 10);
        tournamentId = getIntent().getStringExtra("tournamentId");

        tvScore = findViewById(R.id.tvScore);
        tvMessage = findViewById(R.id.tvMessage);
        ratingBar = findViewById(R.id.ratingBar);
        btnSubmitRating = findViewById(R.id.btnSubmitRating);
        btnDone = findViewById(R.id.btnDone);

        tvScore.setText(score + " / " + total);

        String message;
        if (score == total) message = "Perfect score! Outstanding!";
        else if (score >= total * 0.8) message = "Excellent work!";
        else if (score >= total * 0.6) message = "Good job! Keep it up!";
        else if (score >= total * 0.4) message = "Not bad! Try again next time.";
        else message = "Keep studying and try again!";
        tvMessage.setText(message);

        btnSubmitRating.setOnClickListener(v -> submitRating());

        btnDone.setOnClickListener(v -> {
            Intent intent = new Intent(this, PlayerDashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void submitRating() {
        if (ratingSubmitted) { Toast.makeText(this, "Already rated!", Toast.LENGTH_SHORT).show(); return; }

        float playerRating = ratingBar.getRating();
        if (playerRating == 0) { Toast.makeText(this, "Please select a rating (1-5 stars)", Toast.LENGTH_SHORT).show(); return; }

        db.collection("tournaments").document(tournamentId).get()
                .addOnSuccessListener(doc -> {
                    float currentRating = 0;
                    int currentCount = 0;
                    if (doc.exists()) {
                        Object r = doc.get("rating");
                        Object c = doc.get("ratingCount");
                        if (r != null) currentRating = ((Number) r).floatValue();
                        if (c != null) currentCount = ((Number) c).intValue();
                    }

                    float newRating = ((currentRating * currentCount) + playerRating) / (currentCount + 1);
                    int newCount = currentCount + 1;

                    Map<String, Object> update = new HashMap<>();
                    update.put("rating", newRating);
                    update.put("ratingCount", newCount);

                    db.collection("tournaments").document(tournamentId).update(update)
                            .addOnSuccessListener(aVoid -> {
                                ratingSubmitted = true;
                                btnSubmitRating.setEnabled(false);
                                btnSubmitRating.setText("Rating submitted!");
                                Toast.makeText(this, "Thank you for your rating!", Toast.LENGTH_SHORT).show();
                            });
                });
    }
}