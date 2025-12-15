package com.edu.englishapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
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
 * Saga Map style adapter for lessons.
 * Displays lessons in a vertical path-like layout.
 */
public class SagaLessonAdapter extends RecyclerView.Adapter<SagaLessonAdapter.LessonViewHolder> {

    private List<Lesson> lessons = new ArrayList<>();
    private final OnLessonClickListener listener;
    private final Context context;

    // Map lesson icon names to drawable resource IDs
    private static final Map<String, Integer> ICON_MAP = new HashMap<>();
    static {
        ICON_MAP.put("ic_lesson_animals", R.drawable.ic_lesson_animals);
        ICON_MAP.put("ic_lesson_colors", R.drawable.ic_lesson_colors);
        ICON_MAP.put("ic_lesson_fruits", R.drawable.ic_lesson_fruits);
        ICON_MAP.put("ic_lesson_numbers", R.drawable.ic_lesson_numbers);
    }

    public interface OnLessonClickListener {
        void onLessonClick(Lesson lesson);
    }

    public SagaLessonAdapter(Context context, OnLessonClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setLessons(List<Lesson> lessons) {
        if (lessons != null) {
            this.lessons = lessons;
        } else {
            this.lessons = new ArrayList<>();
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LessonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_saga_lesson, parent, false);
        return new LessonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LessonViewHolder holder, int position) {
        Lesson lesson = lessons.get(position);
        holder.bind(lesson, position);
    }

    @Override
    public int getItemCount() {
        return lessons.size();
    }

    class LessonViewHolder extends RecyclerView.ViewHolder {
        private final CardView cardLesson;
        private final View cardContainer;
        private final ImageView ivLessonIcon;
        private final TextView tvLessonTitle;
        private final TextView tvLessonNumber;
        private final LinearLayout llStars;
        private final TextView tvStar1;
        private final TextView tvStar2;
        private final TextView tvStar3;
        private final View viewLockOverlay;
        private final TextView tvLockIcon;
        private final View viewPathTop;
        private final View viewPathBottom;

        public LessonViewHolder(@NonNull View itemView) {
            super(itemView);
            cardContainer = itemView.findViewById(R.id.cardContainer);
            cardLesson = itemView.findViewById(R.id.cardLesson);
            ivLessonIcon = itemView.findViewById(R.id.ivLessonIcon);
            tvLessonTitle = itemView.findViewById(R.id.tvLessonTitle);
            tvLessonNumber = itemView.findViewById(R.id.tvLessonNumber);
            llStars = itemView.findViewById(R.id.llStars);
            tvStar1 = itemView.findViewById(R.id.tvStar1);
            tvStar2 = itemView.findViewById(R.id.tvStar2);
            tvStar3 = itemView.findViewById(R.id.tvStar3);
            viewLockOverlay = itemView.findViewById(R.id.viewLockOverlay);
            tvLockIcon = itemView.findViewById(R.id.tvLockIcon);
            viewPathTop = itemView.findViewById(R.id.viewPathTop);
            viewPathBottom = itemView.findViewById(R.id.viewPathBottom);
        }

        public void bind(Lesson lesson, int position) {
            // Set lesson number
            tvLessonNumber.setText(String.valueOf(position + 1));

            // Set lesson title
            tvLessonTitle.setText(lesson.getTitle());

            // Set lesson icon
            Integer iconRes = ICON_MAP.get(lesson.getIconName());
            if (iconRes != null) {
                ivLessonIcon.setImageResource(iconRes);
            }

            // Show/hide path connectors
            viewPathTop.setVisibility(position == 0 ? View.INVISIBLE : View.VISIBLE);
            viewPathBottom.setVisibility(position == lessons.size() - 1 ? View.INVISIBLE : View.VISIBLE);

            // Handle locked/unlocked state
            if (lesson.isUnlocked()) {
                // Unlocked state
                viewLockOverlay.setVisibility(View.GONE);
                tvLockIcon.setVisibility(View.GONE);
                llStars.setVisibility(View.VISIBLE);
                cardLesson.setCardBackgroundColor(context.getResources().getColor(R.color.card_unlocked, null));
                cardLesson.setAlpha(1.0f);

                // Update stars
                updateStars(lesson.getStars());

                // Set click listener
                cardLesson.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onLessonClick(lesson);
                    }
                });
            } else {
                // Locked state
                viewLockOverlay.setVisibility(View.VISIBLE);
                tvLockIcon.setVisibility(View.VISIBLE);
                llStars.setVisibility(View.INVISIBLE);
                cardLesson.setCardBackgroundColor(context.getResources().getColor(R.color.card_locked, null));
                cardLesson.setAlpha(0.7f);

                // Set click listener (will show toast)
                cardLesson.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onLessonClick(lesson);
                    }
                });
            }

            // Note: For simplicity, we removed dynamic left/right alignment
            // All cards will be centered in Saga Map style
        }

        private void updateStars(int stars) {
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

        private int dpToPx(int dp) {
            float density = context.getResources().getDisplayMetrics().density;
            return Math.round(dp * density);
        }
    }
}
