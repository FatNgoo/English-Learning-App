package com.edu.englishapp.adapter;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.edu.englishapp.R;
import com.edu.englishapp.model.Lesson;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Modern, clean adapter for lesson cards.
 * Kid-friendly design with pastel colors.
 */
public class LessonAdapter extends RecyclerView.Adapter<LessonAdapter.LessonViewHolder> {

    private List<Lesson> lessons = new ArrayList<>();
    private final OnLessonClickListener listener;
    private final Context context;

    // Map lesson icons to drawables
    private static final Map<String, Integer> ICON_MAP = new HashMap<>();
    static {
        ICON_MAP.put("ic_lesson_animals", R.drawable.ic_lesson_animals);
        ICON_MAP.put("ic_lesson_colors", R.drawable.ic_lesson_colors);
        ICON_MAP.put("ic_lesson_fruits", R.drawable.ic_lesson_fruits);
        ICON_MAP.put("ic_lesson_numbers", R.drawable.ic_lesson_numbers);
    }

    // Pastel background colors for icons
    private static final int[] PASTEL_COLORS = {
            R.color.pastel_blue,
            R.color.pastel_green,
            R.color.pastel_pink,
            R.color.pastel_yellow,
            R.color.pastel_purple,
            R.color.pastel_orange
    };

    public interface OnLessonClickListener {
        void onLessonClick(Lesson lesson);
    }

    public LessonAdapter(Context context, OnLessonClickListener listener) {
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
                .inflate(R.layout.item_lesson_card, parent, false);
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
        private final View viewIconBackground;
        private final ImageView ivLessonIcon;
        private final TextView tvLessonTitle;
        private final LinearLayout llStars;
        private final TextView tvStar1;
        private final TextView tvStar2;
        private final TextView tvStar3;
        private final View viewLockOverlay;

        public LessonViewHolder(@NonNull View itemView) {
            super(itemView);
            cardLesson = itemView.findViewById(R.id.cardLesson);
            viewIconBackground = itemView.findViewById(R.id.viewIconBackground);
            ivLessonIcon = itemView.findViewById(R.id.ivLessonIcon);
            tvLessonTitle = itemView.findViewById(R.id.tvLessonTitle);
            llStars = itemView.findViewById(R.id.llStars);
            tvStar1 = itemView.findViewById(R.id.tvStar1);
            tvStar2 = itemView.findViewById(R.id.tvStar2);
            tvStar3 = itemView.findViewById(R.id.tvStar3);
            viewLockOverlay = itemView.findViewById(R.id.viewLockOverlay);
        }

        public void bind(Lesson lesson, int position) {
            // Set title
            tvLessonTitle.setText(lesson.getTitle());

            // Set icon
            Integer iconRes = ICON_MAP.get(lesson.getIconName());
            if (iconRes != null && ivLessonIcon != null) {
                ivLessonIcon.setImageResource(iconRes);
            }

            // Set icon background color (rotating pastel colors)
            if (viewIconBackground != null) {
                int colorRes = PASTEL_COLORS[position % PASTEL_COLORS.length];
                if (viewIconBackground.getBackground() instanceof GradientDrawable) {
                    GradientDrawable bg = (GradientDrawable) viewIconBackground.getBackground();
                    bg.setColor(ContextCompat.getColor(context, colorRes));
                } else {
                    viewIconBackground.setBackgroundTintList(
                            ContextCompat.getColorStateList(context, colorRes));
                }
            }

            // Handle locked/unlocked state
            if (lesson.isUnlocked()) {
                // Unlocked - show normally
                if (viewLockOverlay != null) {
                    viewLockOverlay.setVisibility(View.GONE);
                }
                if (cardLesson != null) {
                    cardLesson.setAlpha(1.0f);
                }
                if (llStars != null) {
                    llStars.setVisibility(View.VISIBLE);
                }

                // Update stars
                updateStars(lesson.getStars());

                // Click listener
                View clickTarget = cardLesson != null ? cardLesson : itemView;
                clickTarget.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onLessonClick(lesson);
                    }
                });
            } else {
                // Locked - show overlay
                if (viewLockOverlay != null) {
                    viewLockOverlay.setVisibility(View.VISIBLE);
                }
                if (cardLesson != null) {
                    cardLesson.setAlpha(0.7f);
                }
                if (llStars != null) {
                    llStars.setVisibility(View.INVISIBLE);
                }

                // Click listener (will show locked toast)
                View clickTarget = cardLesson != null ? cardLesson : itemView;
                clickTarget.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onLessonClick(lesson);
                    }
                });
            }
        }

        private void updateStars(int stars) {
            int filledColor = ContextCompat.getColor(context, R.color.star_filled);
            int emptyColor = ContextCompat.getColor(context, R.color.star_empty);

            if (tvStar1 != null) tvStar1.setTextColor(stars >= 1 ? filledColor : emptyColor);
            if (tvStar2 != null) tvStar2.setTextColor(stars >= 2 ? filledColor : emptyColor);
            if (tvStar3 != null) tvStar3.setTextColor(stars >= 3 ? filledColor : emptyColor);
        }
    }
}
