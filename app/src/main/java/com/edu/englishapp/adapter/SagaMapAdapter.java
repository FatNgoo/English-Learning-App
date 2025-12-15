package com.edu.englishapp.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.edu.englishapp.R;
import com.edu.englishapp.model.SagaNode;

import java.util.ArrayList;
import java.util.List;

/**
 * SagaMapAdapter - Adapter for the Saga Map lesson nodes.
 * 
 * Handles node rendering with different states (locked, unlocked, current, completed)
 * and provides curved path effect through alternating margins.
 */
public class SagaMapAdapter extends RecyclerView.Adapter<SagaMapAdapter.NodeViewHolder> {

    private final Context context;
    private final List<SagaNode> nodes;
    private final OnNodeClickListener listener;

    public interface OnNodeClickListener {
        void onNodeClick(SagaNode node);
        void onLockedNodeClick(SagaNode node);
    }

    public SagaMapAdapter(Context context, OnNodeClickListener listener) {
        this.context = context;
        this.nodes = new ArrayList<>();
        this.listener = listener;
    }

    public void setNodes(List<SagaNode> newNodes) {
        nodes.clear();
        if (newNodes != null) {
            nodes.addAll(newNodes);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NodeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_saga_node, parent, false);
        return new NodeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NodeViewHolder holder, int position) {
        SagaNode node = nodes.get(position);
        holder.bind(node, position, nodes.size());
    }

    @Override
    public int getItemCount() {
        return nodes.size();
    }

    class NodeViewHolder extends RecyclerView.ViewHolder {

        private final View pathConnectorTop;
        private final View pathConnectorBottom;
        private final FrameLayout nodeContainer;
        private final CardView cardNode;
        private final FrameLayout iconContainer;
        private final ImageView ivNodeIcon;
        private final TextView tvStageLabel;
        private final TextView tvNodeTitle;
        private final LinearLayout starsContainer;
        private final ImageView star1, star2, star3;
        private final FrameLayout statusContainer;
        private final ImageView ivStatus;
        private final FrameLayout lockOverlay;
        private final View currentIndicator;

        NodeViewHolder(@NonNull View itemView) {
            super(itemView);

            pathConnectorTop = itemView.findViewById(R.id.pathConnectorTop);
            pathConnectorBottom = itemView.findViewById(R.id.pathConnectorBottom);
            nodeContainer = itemView.findViewById(R.id.nodeContainer);
            cardNode = itemView.findViewById(R.id.cardNode);
            iconContainer = itemView.findViewById(R.id.iconContainer);
            ivNodeIcon = itemView.findViewById(R.id.ivNodeIcon);
            tvStageLabel = itemView.findViewById(R.id.tvStageLabel);
            tvNodeTitle = itemView.findViewById(R.id.tvNodeTitle);
            starsContainer = itemView.findViewById(R.id.starsContainer);
            star1 = itemView.findViewById(R.id.star1);
            star2 = itemView.findViewById(R.id.star2);
            star3 = itemView.findViewById(R.id.star3);
            statusContainer = itemView.findViewById(R.id.statusContainer);
            ivStatus = itemView.findViewById(R.id.ivStatus);
            lockOverlay = itemView.findViewById(R.id.lockOverlay);
            currentIndicator = itemView.findViewById(R.id.currentIndicator);
        }

        void bind(SagaNode node, int position, int totalCount) {
            // Set basic info
            tvStageLabel.setText(node.getStageLabel());
            tvNodeTitle.setText(node.getTitle());

            // Set icon and background color based on type
            ivNodeIcon.setImageResource(node.getIconResource());
            int bgColor = ContextCompat.getColor(context, node.getBackgroundColorResource());
            iconContainer.setBackgroundTintList(ColorStateList.valueOf(bgColor));

            // Handle path connectors visibility
            pathConnectorTop.setVisibility(position == 0 ? View.INVISIBLE : View.VISIBLE);
            pathConnectorBottom.setVisibility(position == totalCount - 1 ? View.INVISIBLE : View.VISIBLE);

            // Apply curved path effect - alternate left/right offset
            applyPathOffset(position);

            // Handle node state
            switch (node.getState()) {
                case SagaNode.STATE_COMPLETED:
                    setupCompletedNode(node);
                    break;
                case SagaNode.STATE_CURRENT:
                    setupCurrentNode(node);
                    break;
                case SagaNode.STATE_UNLOCKED:
                    setupUnlockedNode(node);
                    break;
                case SagaNode.STATE_LOCKED:
                default:
                    setupLockedNode(node);
                    break;
            }

            // Set click listeners
            cardNode.setOnClickListener(v -> {
                if (node.isLocked()) {
                    if (listener != null) {
                        listener.onLockedNodeClick(node);
                    }
                } else {
                    if (listener != null) {
                        listener.onNodeClick(node);
                    }
                }
            });
        }

        private void applyPathOffset(int position) {
            // Create curved path effect by alternating margins
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) nodeContainer.getLayoutParams();
            if (params == null) {
                params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
            }

            int offsetDp = 32;
            float density = context.getResources().getDisplayMetrics().density;
            int offsetPx = (int) (offsetDp * density);

            // Alternate left/right offset for curved path effect
            if (position % 2 == 0) {
                params.setMarginStart(0);
                params.setMarginEnd(offsetPx);
            } else {
                params.setMarginStart(offsetPx);
                params.setMarginEnd(0);
            }

            params.gravity = android.view.Gravity.CENTER_HORIZONTAL;
            nodeContainer.setLayoutParams(params);
        }

        private void setupCompletedNode(SagaNode node) {
            // Full opacity
            cardNode.setAlpha(1.0f);
            lockOverlay.setVisibility(View.GONE);
            currentIndicator.setVisibility(View.GONE);

            // Show stars
            starsContainer.setVisibility(View.VISIBLE);
            updateStars(node.getStarsEarned());

            // Checkmark status
            statusContainer.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.pastel_green)));
            ivStatus.setImageResource(R.drawable.ic_check);
        }

        private void setupCurrentNode(SagaNode node) {
            // Full opacity with glow
            cardNode.setAlpha(1.0f);
            lockOverlay.setVisibility(View.GONE);
            currentIndicator.setVisibility(View.VISIBLE);

            // Hide stars (not yet earned)
            starsContainer.setVisibility(View.INVISIBLE);

            // Play button
            statusContainer.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.pastel_green)));
            ivStatus.setImageResource(R.drawable.ic_play);
        }

        private void setupUnlockedNode(SagaNode node) {
            // Full opacity
            cardNode.setAlpha(1.0f);
            lockOverlay.setVisibility(View.GONE);
            currentIndicator.setVisibility(View.GONE);

            // Hide stars
            starsContainer.setVisibility(View.INVISIBLE);

            // Play button
            statusContainer.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.pastel_blue)));
            ivStatus.setImageResource(R.drawable.ic_play);
        }

        private void setupLockedNode(SagaNode node) {
            // Reduced opacity
            cardNode.setAlpha(0.6f);
            lockOverlay.setVisibility(View.VISIBLE);
            currentIndicator.setVisibility(View.GONE);

            // Hide stars
            starsContainer.setVisibility(View.INVISIBLE);

            // Lock icon
            statusContainer.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.text_hint)));
            ivStatus.setImageResource(R.drawable.ic_lock);
        }

        private void updateStars(int starsEarned) {
            star1.setImageResource(starsEarned >= 1 ? R.drawable.ic_star_filled : R.drawable.ic_star_empty);
            star2.setImageResource(starsEarned >= 2 ? R.drawable.ic_star_filled : R.drawable.ic_star_empty);
            star3.setImageResource(starsEarned >= 3 ? R.drawable.ic_star_filled : R.drawable.ic_star_empty);
        }
    }
}
