package com.student.quizapp.player;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

import com.student.quizapp.LoginActivity;
import com.student.quizapp.R;
import com.student.quizapp.models.Tournament;

public class PlayerDashboardActivity extends AppCompatActivity {

    private TabLayout tabLayout;
    private RecyclerView recyclerView;
    private TournamentPlayerAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    private FirebaseFirestore db;
    private String userId;

    private List<Tournament> allTournaments = new ArrayList<>();
    private List<String> participatedIds = new ArrayList<>();
    private int currentTab = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player_dashboard);

        if (getSupportActionBar() != null) getSupportActionBar().setTitle("Quiz Tournaments");

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        tabLayout = findViewById(R.id.tabLayout);
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        tabLayout.addTab(tabLayout.newTab().setText("Ongoing"));
        tabLayout.addTab(tabLayout.newTab().setText("Upcoming"));
        tabLayout.addTab(tabLayout.newTab().setText("Past"));
        tabLayout.addTab(tabLayout.newTab().setText("Participated"));

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TournamentPlayerAdapter(this, new ArrayList<>(), participatedIds,
                tournament -> {
                    if (tournament.isOngoing() && !participatedIds.contains(tournament.getId())) {
                        Intent intent = new Intent(this, QuizActivity.class);
                        intent.putExtra("tournamentId", tournament.getId());
                        startActivity(intent);
                    } else if (participatedIds.contains(tournament.getId())) {
                        Toast.makeText(this, "You already completed this tournament", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "You can only participate in ongoing tournaments", Toast.LENGTH_SHORT).show();
                    }
                });
        recyclerView.setAdapter(adapter);

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                refreshDisplay();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        progressBar.setVisibility(View.VISIBLE);

        db.collection("participations")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(participationDocs -> {
                    participatedIds.clear();
                    for (QueryDocumentSnapshot doc : participationDocs) {
                        String tid = doc.getString("tournamentId");
                        if (tid != null) participatedIds.add(tid);
                    }

                    db.collection("tournaments").get()
                            .addOnSuccessListener(tournamentDocs -> {
                                allTournaments.clear();
                                for (QueryDocumentSnapshot doc : tournamentDocs) {
                                    Tournament t = doc.toObject(Tournament.class);
                                    t.setId(doc.getId());
                                    allTournaments.add(t);
                                }
                                progressBar.setVisibility(View.GONE);
                                refreshDisplay();
                            })
                            .addOnFailureListener(e -> {
                                progressBar.setVisibility(View.GONE);
                                Toast.makeText(this, "Error loading tournaments", Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error loading data", Toast.LENGTH_SHORT).show();
                });
    }

    private void refreshDisplay() {
        List<Tournament> filtered = new ArrayList<>();
        for (Tournament t : allTournaments) {
            switch (currentTab) {
                case 0: if (t.isOngoing()) filtered.add(t); break;
                case 1: if (t.isUpcoming()) filtered.add(t); break;
                case 2: if (t.isPast() && !participatedIds.contains(t.getId())) filtered.add(t); break;
                case 3: if (participatedIds.contains(t.getId())) filtered.add(t); break;
            }
        }
        adapter.updateList(filtered);
        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Logout");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 1) {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }
        return super.onOptionsItemSelected(item);
    }
}