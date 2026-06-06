package com.student.quizapp.player;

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

public class TournamentPlayerAdapter extends RecyclerView.Adapter<TournamentPlayerAdapter.ViewHolder> {

    private Context context;
    private List<Tournament> list;
    private List<String> participatedIds;
    private OnClickListener listener;
    private SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    public interface OnClickListener {
        void onClick(Tournament t);
    }

    public TournamentPlayerAdapter(Context context, List<Tournament> list,
                                   List<String> participatedIds, OnClickListener listener) {
        this.context = context;
        this.list = list;
        this.participatedIds = participatedIds;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_tournament_player, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Tournament t = list.get(position);

        holder.tvName.setText(t.getName());
        holder.tvCategory.setText(t.getCategory() + " • " + t.getDifficulty());

        String dates = "";
        if (t.getStartDate() != null && t.getEndDate() != null) {
            dates = sdf.format(t.getStartDate().toDate()) + " → " + sdf.format(t.getEndDate().toDate());
        }
        holder.tvDates.setText(dates);
        holder.tvRating.setText(String.format(Locale.getDefault(), "★ %.1f", t.getRating()));

        boolean participated = participatedIds.contains(t.getId());
        boolean canPlay = t.isOngoing() && !participated;

        if (participated) {
            holder.tvStatus.setText("COMPLETED");
            holder.tvStatus.setBackgroundColor(0xFF9C27B0);
        } else if (t.isOngoing()) {
            holder.tvStatus.setText("PLAY NOW");
            holder.tvStatus.setBackgroundColor(0xFF4CAF50);
        } else if (t.isUpcoming()) {
            holder.tvStatus.setText("UPCOMING");
            holder.tvStatus.setBackgroundColor(0xFF2196F3);
        } else {
            holder.tvStatus.setText("ENDED");
            holder.tvStatus.setBackgroundColor(0xFF9E9E9E);
        }

        holder.card.setAlpha(canPlay ? 1.0f : 0.7f);
        holder.card.setOnClickListener(v -> listener.onClick(t));
    }

    @Override
    public int getItemCount() { return list.size(); }

    public void updateList(List<Tournament> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView card;
        TextView tvName, tvCategory, tvDates, tvRating, tvStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardTournament);
            tvName = itemView.findViewById(R.id.tvTournamentName);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDates = itemView.findViewById(R.id.tvDates);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}