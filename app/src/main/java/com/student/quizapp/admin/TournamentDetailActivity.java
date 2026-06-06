package com.student.quizapp.admin;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.student.quizapp.R;
import com.student.quizapp.models.Tournament;

public class TournamentDetailActivity extends AppCompatActivity {

    private TextView tvCategory, tvDifficulty, tvStartDate, tvEndDate, tvRatingDisplay, tvQuestionCount;
    private EditText etName;
    private Button btnUpdate, btnDelete;
    private RatingBar ratingBarDisplay;
    private ProgressBar progressBar;

    private FirebaseFirestore db;
    private String tournamentId;
    private Tournament tournament;
    private Date newStartDate, newEndDate;
    private SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tournament_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Tournament Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = FirebaseFirestore.getInstance();
        tournamentId = getIntent().getStringExtra("tournamentId");

        etName = findViewById(R.id.etName);
        tvCategory = findViewById(R.id.tvCategory);
        tvDifficulty = findViewById(R.id.tvDifficulty);
        tvStartDate = findViewById(R.id.tvStartDate);
        tvEndDate = findViewById(R.id.tvEndDate);
        ratingBarDisplay = findViewById(R.id.ratingBarDisplay);
        tvRatingDisplay = findViewById(R.id.tvRatingDisplay);
        tvQuestionCount = findViewById(R.id.tvQuestionCount);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        progressBar = findViewById(R.id.progressBar);

        tvStartDate.setOnClickListener(v -> showDatePicker(true));
        tvEndDate.setOnClickListener(v -> showDatePicker(false));

        btnUpdate.setOnClickListener(v -> updateTournament());
        btnDelete.setOnClickListener(v -> confirmDelete());

        loadTournament();
    }

    private void loadTournament() {
        progressBar.setVisibility(View.VISIBLE);
        db.collection("tournaments").document(tournamentId).get()
                .addOnSuccessListener(doc -> {
                    tournament = doc.toObject(Tournament.class);
                    tournament.setId(doc.getId());
                    populateFields();
                    progressBar.setVisibility(View.GONE);
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Could not load tournament", Toast.LENGTH_SHORT).show();
                });
    }

    private void populateFields() {
        etName.setText(tournament.getName());
        tvCategory.setText("Category: " + tournament.getCategory());
        tvDifficulty.setText("Difficulty: " + tournament.getDifficulty());

        if (tournament.getStartDate() != null) {
            newStartDate = tournament.getStartDate().toDate();
            tvStartDate.setText("Start: " + sdf.format(newStartDate));
        }
        if (tournament.getEndDate() != null) {
            newEndDate = tournament.getEndDate().toDate();
            tvEndDate.setText("End: " + sdf.format(newEndDate));
        }

        ratingBarDisplay.setRating(tournament.getRating());
        ratingBarDisplay.setIsIndicator(true);

        float rating = tournament.getRating();
        int count = tournament.getRatingCount();
        tvRatingDisplay.setText(String.format(Locale.getDefault(),
                "Average Rating: %.1f/5 (%d ratings)", rating, count));

        if (tournament.getQuestions() != null) {
            tvQuestionCount.setText("Questions: " + tournament.getQuestions().size());
        }
    }

    private void showDatePicker(boolean isStart) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year, month, day, 0, 0, 0);
            if (isStart) {
                newStartDate = selected.getTime();
                tvStartDate.setText("Start: " + sdf.format(newStartDate));
            } else {
                newEndDate = selected.getTime();
                tvEndDate.setText("End: " + sdf.format(newEndDate));
            }
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateTournament() {
        String newName = etName.getText().toString().trim();
        if (newName.isEmpty()) { etName.setError("Name required"); return; }
        if (newStartDate == null || newEndDate == null) {
            Toast.makeText(this, "Both dates required", Toast.LENGTH_SHORT).show(); return;
        }
        if (newEndDate.before(newStartDate)) {
            Toast.makeText(this, "End date must be after start date", Toast.LENGTH_SHORT).show(); return;
        }

        progressBar.setVisibility(View.VISIBLE);

        Map<String, Object> updates = new HashMap<>();
        updates.put("name", newName);
        updates.put("startDate", new Timestamp(newStartDate));
        updates.put("endDate", new Timestamp(newEndDate));

        db.collection("tournaments").document(tournamentId).update(updates)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Tournament updated!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Tournament")
                .setMessage("Are you sure you want to delete \"" + tournament.getName() + "\"? This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteTournament())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteTournament() {
        progressBar.setVisibility(View.VISIBLE);
        db.collection("tournaments").document(tournamentId).delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Tournament deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public boolean onSupportNavigateUp() { onBackPressed(); return true; }
}