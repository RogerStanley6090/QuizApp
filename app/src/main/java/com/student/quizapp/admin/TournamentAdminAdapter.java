package com.student.quizapp.admin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

import com.student.quizapp.R;
import com.student.quizapp.models.Tournament;

public class TournamentAdminAdapter extends RecyclerView.Adapter<TournamentAdminAdapter.TournamentViewHolder> {

    private Context context;
    private List<Tournament> tournamentList;
    private OnTournamentClickListener clickListener;

    public interface OnTournamentClickListener {
        void onClick(Tournament tournament);
    }

    public TournamentAdminAdapter(Context context, List<Tournament> list, OnTournamentClickListener listener) {
        this.context = context;
        this.tournamentList = list;
        this.clickListener = listener;
    }

    @NonNull
    @Override
    public TournamentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_tournament_admin, parent, false);
        return new TournamentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TournamentViewHolder holder, int position) {
        Tournament t = tournamentList.get(position);
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

        holder.tvName.setText(t.getName());
        holder.tvCategory.setText("Category: " + t.getCategory());
        holder.tvDifficulty.setText("Difficulty: " + t.getDifficulty());
        holder.tvRating.setText(String.format(Locale.getDefault(), "Rating: %.1f/5", t.getRating()));

        if (t.getStartDate() != null && t.getEndDate() != null) {
            holder.tvDates.setText(
                    sdf.format(t.getStartDate().toDate()) + " → " + sdf.format(t.getEndDate().toDate())
            );
        }

        if (t.isOngoing()) {
            holder.tvStatus.setText("ONGOING");
            holder.tvStatus.setBackgroundColor(0xFF4CAF50);
        } else if (t.isUpcoming()) {
            holder.tvStatus.setText("UPCOMING");
            holder.tvStatus.setBackgroundColor(0xFF2196F3);
        } else {
            holder.tvStatus.setText("PAST");
            holder.tvStatus.setBackgroundColor(0xFF9E9E9E);
        }

        holder.card.setOnClickListener(v -> clickListener.onClick(t));
    }

    @Override
    public int getItemCount() { return tournamentList.size(); }

    static class TournamentViewHolder extends RecyclerView.ViewHolder {
        CardView card;
        TextView tvName, tvCategory, tvDifficulty, tvDates, tvRating, tvStatus;

        TournamentViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardTournament);
            tvName = itemView.findViewById(R.id.tvTournamentName);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDifficulty = itemView.findViewById(R.id.tvDifficulty);
            tvDates = itemView.findViewById(R.id.tvDates);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}