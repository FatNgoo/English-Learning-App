package com.edu.englishapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.edu.englishapp.R;
import com.edu.englishapp.model.Lesson;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapter for displaying lessons in a grid.
 */
public class LessonAdapter extends RecyclerView.Adapter<LessonAdapter.LessonViewHolder> {

    private List<Lesson> lessons = new ArrayList<>();
    private final OnLessonClickListener listener;
    private final Context context;

    // Map lesson icon names to emoji icons
    private static final Map<String, String> LESSON_ICONS = new HashMap<>();
    static {
        LESSON_ICONS.put("ic_lesson_animals", "🐱");
        LESSON_ICONS.put("ic_lesson_colors", "🎨");
        LESSON_ICONS.put("ic_lesson_fruits", "🍎");
        LESSON_ICONS.put("ic_lesson_numbers", "🔢");
    }

    public interface OnLessonClickListener {
        void onLessonClick(Lesson lesson);
    }

    public LessonAdapter(Context context, OnLessonClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setLessons(List<Lesson> lessons) {
        this.lessons = lessons;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LessonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lesson_card, parent, false);
        return new LessonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LessonViewHolder holder, int position) {
        Lesson lesson = lessons.get(position);
        holder.bind(lesson);
    }

    @Override
    public int getItemCount() {
        return lessons.size();
    }

    class LessonViewHolder extends RecyclerView.ViewHolder {
        private final CardView cardView;
        private final TextView tvLessonIcon;
        private final TextView tvLessonTitle;
        private final TextView tvStar1;
        private final TextView tvStar2;
        private final TextView tvStar3;
        private final TextView tvStatus;
        private final TextView tvLockIcon;
        private final LinearLayout llStars;

        public LessonViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            tvLessonIcon = itemView.findViewById(R.id.tvLessonIcon);
            tvLessonTitle = itemView.findViewById(R.id.tvLessonTitle);
            tvStar1 = itemView.findViewById(R.id.tvStar1);
            tvStar2 = itemView.findViewById(R.id.tvStar2);
            tvStar3 = itemView.findViewById(R.id.tvStar3);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvLockIcon = itemView.findViewById(R.id.tvLockIcon);
            llStars = itemView.findViewById(R.id.llStars);
        }

        public void bind(Lesson lesson) {
            // Set lesson icon
            String iconEmoji = LESSON_ICONS.getOrDefault(lesson.getIconName(), "📚");
            tvLessonIcon.setText(iconEmoji);

            // Set title
            tvLessonTitle.setText(lesson.getTitle());

            // Handle locked/unlocked state
            if (lesson.isUnlocked()) {
                // Unlocked lesson
                tvLockIcon.setVisibility(View.GONE);
                tvLessonIcon.setAlpha(1.0f);
                llStars.setVisibility(View.VISIBLE);
                cardView.setCardBackgroundColor(context.getResources().getColor(R.color.white, null));

                // Set stars
                updateStars(lesson.getStars());

                // Set status text
                if (lesson.isCompleted()) {
                    tvStatus.setText("Completed! ✓");
                    tvStatus.setTextColor(context.getResources().getColor(R.color.correct_green, null));
                } else {
                    tvStatus.setText("Tap to start!");
                    tvStatus.setTextColor(context.getResources().getColor(R.color.text_secondary, null));
                }

                // Set click listener
                cardView.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onLessonClick(lesson);
                    }
                });

            } else {
                // Locked lesson
                tvLockIcon.setVisibility(View.VISIBLE);
                tvLessonIcon.setAlpha(0.4f);
                llStars.setVisibility(View.INVISIBLE);
                cardView.setCardBackgroundColor(context.getResources().getColor(R.color.locked_overlay, null));
                tvStatus.setText("🔒 Locked");
                tvStatus.setTextColor(context.getResources().getColor(R.color.text_secondary, null));

                // Disable click
                cardView.setOnClickListener(null);
                cardView.setClickable(false);
            }
        }

        private void updateStars(int stars) {
            // Update star display
            tvStar1.setText(stars >= 1 ? "★" : "☆");
            tvStar1.setTextColor(context.getResources().getColor(
                    stars >= 1 ? R.color.star_filled : R.color.star_empty, null));

            tvStar2.setText(stars >= 2 ? "★" : "☆");
            tvStar2.setTextColor(context.getResources().getColor(
                    stars >= 2 ? R.color.star_filled : R.color.star_empty, null));

            tvStar3.setText(stars >= 3 ? "★" : "☆");
            tvStar3.setTextColor(context.getResources().getColor(
                    stars >= 3 ? R.color.star_filled : R.color.star_empty, null));
        }
    }
}
