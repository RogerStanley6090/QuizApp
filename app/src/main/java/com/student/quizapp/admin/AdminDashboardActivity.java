package com.student.quizapp.admin;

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

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

import com.student.quizapp.LoginActivity;
import com.student.quizapp.R;
import com.student.quizapp.models.Tournament;

public class AdminDashboardActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TournamentAdminAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private FloatingActionButton fabCreate;

    private FirebaseFirestore db;
    private List<Tournament> tournamentList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        if (getSupportActionBar() != null) getSupportActionBar().setTitle("Admin Dashboard");

        db = FirebaseFirestore.getInstance();

        recyclerView = findViewById(R.id.recyclerViewTournaments);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        fabCreate = findViewById(R.id.fabCreateTournament);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TournamentAdminAdapter(this, tournamentList, tournament -> {
            Intent intent = new Intent(this, TournamentDetailActivity.class);
            intent.putExtra("tournamentId", tournament.getId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        fabCreate.setOnClickListener(v -> {
            startActivity(new Intent(this, CreateTournamentActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTournaments();
    }

    private void loadTournaments() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        db.collection("tournaments")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    tournamentList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Tournament t = doc.toObject(Tournament.class);
                        t.setId(doc.getId());
                        tournamentList.add(t);
                    }
                    adapter.notifyDataSetChanged();
                    progressBar.setVisibility(View.GONE);
                    tvEmpty.setVisibility(tournamentList.isEmpty() ? View.VISIBLE : View.GONE);
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to load: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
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