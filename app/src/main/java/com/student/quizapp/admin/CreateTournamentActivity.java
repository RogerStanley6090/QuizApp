package com.student.quizapp.admin;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.student.quizapp.R;
import com.student.quizapp.models.Question;
import com.student.quizapp.network.OpenTDBService;
import com.student.quizapp.network.RetrofitClient;

public class CreateTournamentActivity extends AppCompatActivity {

    private EditText etName;
    private Spinner spinnerCategory, spinnerDifficulty;
    private TextView tvStartDate, tvEndDate;
    private RatingBar ratingBar;
    private Button btnCreate;
    private ProgressBar progressBar;

    private FirebaseFirestore db;
    private Date selectedStartDate, selectedEndDate;

    private static final String[] CATEGORY_NAMES = {
            "General Knowledge", "Science & Nature", "Science: Computers",
            "History", "Geography", "Entertainment: Music", "Sports", "Mythology"
    };
    private static final int[] CATEGORY_IDS = {9, 17, 18, 23, 22, 12, 21, 20};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_tournament);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Create Tournament");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = FirebaseFirestore.getInstance();

        etName = findViewById(R.id.etTournamentName);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        tvStartDate = findViewById(R.id.tvStartDate);
        tvEndDate = findViewById(R.id.tvEndDate);
        ratingBar = findViewById(R.id.ratingBar);
        btnCreate = findViewById(R.id.btnCreate);
        progressBar = findViewById(R.id.progressBar);

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, CATEGORY_NAMES);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        ArrayAdapter<String> difficultyAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, new String[]{"easy", "medium", "hard"});
        difficultyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(difficultyAdapter);

        tvStartDate.setOnClickListener(v -> showDatePicker(true));
        tvEndDate.setOnClickListener(v -> showDatePicker(false));

        btnCreate.setOnClickListener(v -> createTournament());
    }

    private void showDatePicker(boolean isStartDate) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year, month, day, 0, 0, 0);
            if (isStartDate) {
                selectedStartDate = selected.getTime();
                tvStartDate.setText("Start: " + day + "/" + (month+1) + "/" + year);
            } else {
                selectedEndDate = selected.getTime();
                tvEndDate.setText("End: " + day + "/" + (month+1) + "/" + year);
            }
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void createTournament() {
        String name = etName.getText().toString().trim();
        if (TextUtils.isEmpty(name)) { etName.setError("Enter tournament name"); return; }
        if (selectedStartDate == null) { Toast.makeText(this, "Select start date", Toast.LENGTH_SHORT).show(); return; }
        if (selectedEndDate == null) { Toast.makeText(this, "Select end date", Toast.LENGTH_SHORT).show(); return; }
        if (selectedEndDate.before(selectedStartDate)) {
            Toast.makeText(this, "End date must be after start date", Toast.LENGTH_SHORT).show(); return;
        }

        int categoryIndex = spinnerCategory.getSelectedItemPosition();
        String categoryName = CATEGORY_NAMES[categoryIndex];
        int categoryId = CATEGORY_IDS[categoryIndex];
        String difficulty = spinnerDifficulty.getSelectedItem().toString();
        float rating = ratingBar.getRating();

        progressBar.setVisibility(View.VISIBLE);
        btnCreate.setEnabled(false);
        btnCreate.setText("Fetching questions...");

        RetrofitClient.getOpenTDBService().getQuestions(10, categoryId, difficulty)
                .enqueue(new Callback<OpenTDBService.OpenTDBResponse>() {
                    @Override
                    public void onResponse(Call<OpenTDBService.OpenTDBResponse> call,
                                           Response<OpenTDBService.OpenTDBResponse> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().responseCode == 0
                                && response.body().results != null) {
                            List<Question> questions = convertQuestions(response.body().results);
                            saveTournament(name, categoryName, categoryId, difficulty,
                                    selectedStartDate, selectedEndDate, rating, questions);
                        } else {
                            progressBar.setVisibility(View.GONE);
                            btnCreate.setEnabled(true);
                            btnCreate.setText("Create Tournament");
                            Toast.makeText(CreateTournamentActivity.this,
                                    "Failed to fetch questions from OpenTDB. Check internet.", Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<OpenTDBService.OpenTDBResponse> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        btnCreate.setEnabled(true);
                        btnCreate.setText("Create Tournament");
                        Toast.makeText(CreateTournamentActivity.this,
                                "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private List<Question> convertQuestions(List<OpenTDBService.OpenTDBQuestion> rawQuestions) {
        List<Question> questions = new ArrayList<>();
        for (OpenTDBService.OpenTDBQuestion raw : rawQuestions) {
            List<String> allAnswers = new ArrayList<>(raw.incorrectAnswers);
            allAnswers.add(raw.correctAnswer);
            Collections.shuffle(allAnswers);
            questions.add(new Question(raw.question, raw.correctAnswer, allAnswers, raw.type));
        }
        return questions;
    }

    private void saveTournament(String name, String category, int categoryId, String difficulty,
                                Date start, Date end, float rating, List<Question> questions) {
        btnCreate.setText("Saving...");
        String adminUid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("category", category);
        data.put("categoryId", categoryId);
        data.put("difficulty", difficulty);
        data.put("startDate", new Timestamp(start));
        data.put("endDate", new Timestamp(end));
        data.put("rating", rating);
        data.put("ratingCount", 1);
        data.put("createdBy", adminUid);

        List<Map<String, Object>> questionMaps = new ArrayList<>();
        for (Question q : questions) {
            Map<String, Object> qMap = new HashMap<>();
            qMap.put("question", q.getQuestion());
            qMap.put("correctAnswer", q.getCorrectAnswer());
            qMap.put("allAnswers", q.getAllAnswers());
            qMap.put("type", q.getType());
            questionMaps.add(qMap);
        }
        data.put("questions", questionMaps);

        db.collection("tournaments").add(data)
                .addOnSuccessListener(ref -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Tournament created with " + questions.size() + " questions!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnCreate.setEnabled(true);
                    btnCreate.setText("Create Tournament");
                    Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public boolean onSupportNavigateUp() { onBackPressed(); return true; }
}