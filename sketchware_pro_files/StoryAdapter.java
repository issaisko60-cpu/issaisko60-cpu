package com.example.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.models.Story;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class StoryAdapter extends RecyclerView.Adapter<StoryAdapter.StoryViewHolder> {

    private Context context;
    private List<Story> storyList;

    public StoryAdapter(Context context, List<Story> storyList) {
        this.context = context;
        this.storyList = storyList;
    }

    @NonNull
    @Override
    public StoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = parent.getContext().getResources().getIdentifier("item_story", "layout", parent.getContext().getPackageName());
        View view = LayoutInflater.from(context).inflate(layoutId, parent, false);
        return new StoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StoryViewHolder holder, int position) {
        Story story = storyList.get(position);

        holder.tvAuthor.setText(story.getAuthorName());
        
        // Active vs Inactive border styling
        if (story.isLive()) {
            holder.cardBorder.setStrokeColor(Color.parseColor("#1877F2")); // Vibrant Facebook Blue
        } else {
            holder.cardBorder.setStrokeColor(Color.parseColor("#B0BEC5")); // Subtle Grey
        }

        // Set placeholder profile background
        holder.imgAvatar.setBackgroundColor(Color.parseColor("#ECEFF1"));
    }

    @Override
    public int getItemCount() {
        return storyList.size();
    }

    public static class StoryViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardBorder;
        ImageView imgAvatar;
        TextView tvAuthor;

        public StoryViewHolder(@NonNull View itemView) {
            super(itemView);
            Context ctx = itemView.getContext();
            String pkg = ctx.getPackageName();

            int cardBorderId = ctx.getResources().getIdentifier("card_story_border", "id", pkg);
            int imgAvatarId = ctx.getResources().getIdentifier("img_story_avatar", "id", pkg);
            int tvAuthorId = ctx.getResources().getIdentifier("tv_story_author", "id", pkg);

            cardBorder = itemView.findViewById(cardBorderId);
            imgAvatar = itemView.findViewById(imgAvatarId);
            tvAuthor = itemView.findViewById(tvAuthorId);
        }
    }
}
