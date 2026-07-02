package com.example.adapters;

import android.content.Context;
import android.graphics.Color;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.models.Post;
import com.example.db.DatabaseHelper;

import java.util.List;

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.PostViewHolder> {

    private Context context;
    private List<Post> postList;
    private DatabaseHelper dbHelper;

    public PostAdapter(Context context, List<Post> postList) {
        this.context = context;
        this.postList = postList;
        this.dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Layout file we created earlier: item_post.xml
        int layoutId = parent.getContext().getResources().getIdentifier("item_post", "layout", parent.getContext().getPackageName());
        View view = LayoutInflater.from(context).inflate(layoutId, parent, false);
        return new PostViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        Post post = postList.get(position);

        // Bind standard text details
        holder.tvUserName.setText(post.getAuthorName());
        holder.tvPostText.setText(post.getContent());

        // Relative timestamp formatting
        CharSequence relativeTime = DateUtils.getRelativeTimeSpanString(
                post.getTimestamp(),
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS
        );
        holder.tvPostTime.setText(relativeTime);

        // Set optional colors for the profile placeholder avatar
        holder.imgProfilePhoto.setBackgroundColor(Color.parseColor("#E0E0E0"));

        // Hide or show post image
        if (post.getImageUrl() != null && !post.getImageUrl().isEmpty()) {
            holder.imgPostImage.setVisibility(View.VISIBLE);
            // In a real Sketchware project you can use Glide/Picasso to load:
            // Glide.with(context).load(post.getImageUrl()).into(holder.imgPostImage);
        } else {
            holder.imgPostImage.setVisibility(View.GONE);
        }

        // Handle Facebook-style text background color
        if (post.getImageBgColorHex() != null && !post.getImageBgColorHex().isEmpty()) {
            try {
                holder.tvPostText.setBackgroundColor(Color.parseColor(post.getImageBgColorHex()));
                holder.tvPostText.setTextColor(Color.WHITE);
                holder.tvPostText.setPadding(32, 48, 32, 48);
            } catch (Exception e) {
                // In case color hex was invalid
            }
        } else {
            holder.tvPostText.setBackgroundColor(Color.TRANSPARENT);
            holder.tvPostText.setTextColor(Color.parseColor("#37474F"));
            holder.tvPostText.setPadding(0, 0, 0, 0);
        }
    }

    @Override
    public int getItemCount() {
        return postList.size();
    }

    public static class PostViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProfilePhoto;
        TextView tvUserName;
        TextView tvPostTime;
        TextView tvPostText;
        ImageView imgPostImage;

        public PostViewHolder(@NonNull View itemView) {
            super(itemView);
            
            Context ctx = itemView.getContext();
            String pkg = ctx.getPackageName();
            
            // Resolve view resource IDs safely
            int profilePhotoId = ctx.getResources().getIdentifier("profile_photo", "id", pkg);
            int userNameId = ctx.getResources().getIdentifier("user_name", "id", pkg);
            int postTimeId = ctx.getResources().getIdentifier("post_time", "id", pkg);
            int postTextId = ctx.getResources().getIdentifier("post_text", "id", pkg);
            int imagePlaceholderId = ctx.getResources().getIdentifier("image_placeholder", "id", pkg);

            imgProfilePhoto = itemView.findViewById(profilePhotoId);
            tvUserName = itemView.findViewById(userNameId);
            tvPostTime = itemView.findViewById(postTimeId);
            tvPostText = itemView.findViewById(postTextId);
            imgPostImage = itemView.findViewById(imagePlaceholderId);
        }
    }
}
