package edu.sjsu.android.nutrical.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import edu.sjsu.android.nutrical.R;
import edu.sjsu.android.nutrical.models.Achievement;

public class AchievementsAdapter extends RecyclerView.Adapter<AchievementsAdapter.AchievementViewHolder> {
    private List<Achievement> achievements;

    public AchievementsAdapter(List<Achievement> achievements) {
        this.achievements = achievements != null ? achievements : new ArrayList<>();
    }

    @NonNull
    @Override
    public AchievementViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_achievement, parent, false);
        return new AchievementViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AchievementViewHolder holder, int position) {
        Achievement achievement = achievements.get(position);
        holder.bind(achievement);
    }

    @Override
    public int getItemCount() {
        return achievements.size();
    }

    public void setAchievements(List<Achievement> achievements) {
        this.achievements = achievements != null ? achievements : new ArrayList<>();
        notifyDataSetChanged();
    }

    static class AchievementViewHolder extends RecyclerView.ViewHolder {
        private ImageView achievementIcon;
        private TextView achievementTitle;
        private TextView achievementDescription;
        private TextView unlockedBadge;
        private ProgressBar achievementProgress;
        private TextView progressText;

        public AchievementViewHolder(@NonNull View itemView) {
            super(itemView);
            achievementIcon = itemView.findViewById(R.id.achievementIcon);
            achievementTitle = itemView.findViewById(R.id.achievementTitle);
            achievementDescription = itemView.findViewById(R.id.achievementDescription);
            unlockedBadge = itemView.findViewById(R.id.unlockedBadge);
            achievementProgress = itemView.findViewById(R.id.achievementProgress);
            progressText = itemView.findViewById(R.id.progressText);
        }

        public void bind(Achievement achievement) {
            achievementTitle.setText(achievement.getTitle());
            achievementDescription.setText(achievement.getDescription());
            achievementIcon.setImageResource(achievement.getIconResource());

            int progress = achievement.getProgressPercentage();
            achievementProgress.setProgress(progress);
            progressText.setText(achievement.getProgress() + "/" + achievement.getTarget());

            if (achievement.isUnlocked()) {
                unlockedBadge.setVisibility(View.VISIBLE);
                achievementIcon.setAlpha(1.0f);
                achievementTitle.setAlpha(1.0f);
                achievementDescription.setAlpha(1.0f);
            } else {
                unlockedBadge.setVisibility(View.GONE);
                achievementIcon.setAlpha(0.4f);
                achievementTitle.setAlpha(0.6f);
                achievementDescription.setAlpha(0.6f);
            }
        }
    }
}
