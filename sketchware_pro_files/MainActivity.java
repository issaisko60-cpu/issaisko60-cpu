package com.example.activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.db.DatabaseHelper;
import com.example.models.Post;
import com.example.models.Profile;
import com.example.models.Story;
import com.example.adapters.PostAdapter;
import com.example.adapters.StoryAdapter;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private SharedPreferences sharedPrefs;
    private DatabaseHelper dbHelper;
    private boolean isHausa = true;

    // View bindings
    private Toolbar toolbar;
    private TextView tvAppTitle;
    private Button btnLangToggle;
    private SwitchMaterial switchPersonalization;
    private RecyclerView recyclerStories;
    private RecyclerView recyclerPosts;
    private FloatingActionButton fabAddPost;

    // Lists and adapters
    private List<Story> storyList = new ArrayList<>();
    private List<Post> postList = new ArrayList<>();
    private StoryAdapter storyAdapter;
    private PostAdapter postAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Resolve layout ID safely
        int layoutId = getResources().getIdentifier("activity_main", "layout", getPackageName());
        setContentView(layoutId);

        sharedPrefs = getSharedPreferences("SadaPrefs", Context.MODE_PRIVATE);
        dbHelper = new DatabaseHelper(this);
        isHausa = sharedPrefs.getBoolean("is_hausa", true);

        // Bind layouts
        initViews();

        // Load content
        loadStories();
        loadPosts();

        // Setup events
        setupListeners();
    }

    private void initViews() {
        String pkg = getPackageName();

        toolbar = findViewById(getResources().getIdentifier("toolbar", "id", pkg));
        tvAppTitle = findViewById(getResources().getIdentifier("app_title", "id", pkg));
        btnLangToggle = findViewById(getResources().getIdentifier("btn_lang_toggle", "id", pkg));
        switchPersonalization = findViewById(getResources().getIdentifier("switch_personalization", "id", pkg));
        recyclerStories = findViewById(getResources().getIdentifier("recycler_stories", "id", pkg));
        recyclerPosts = findViewById(getResources().getIdentifier("recycler_posts", "id", pkg));
        fabAddPost = findViewById(getResources().getIdentifier("fab_add_post", "id", pkg));

        setSupportActionBar(toolbar);

        // Setup Horizontal Stories recycler
        recyclerStories.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        storyAdapter = new StoryAdapter(this, storyList);
        recyclerStories.setAdapter(storyAdapter);

        // Setup Vertical Posts recycler
        recyclerPosts.setLayoutManager(new LinearLayoutManager(this));
        postAdapter = new PostAdapter(this, postList);
        recyclerPosts.setAdapter(postAdapter);

        updateLanguageUI();
    }

    private void updateLanguageUI() {
        if (isHausa) {
            tvAppTitle.setText("Sada Zumunta");
            btnLangToggle.setText("EN");
            switchPersonalization.setText("Tsarukan Abinci (Personalized Feed)");
            fabAddPost.setContentDescription("Sanya Sabon Kalami");
        } else {
            tvAppTitle.setText("Sada Zumunta");
            btnLangToggle.setText("HA");
            switchPersonalization.setText("Personalized Feed");
            fabAddPost.setContentDescription("Create New Post");
        }
    }

    private void setupListeners() {
        // Toggle language
        btnLangToggle.setOnClickListener(v -> {
            isHausa = !isHausa;
            sharedPrefs.edit().putBoolean("is_hausa", isHausa).apply();
            updateLanguageUI();
            
            // Reload adapters to update internal text if needed
            loadStories();
            loadPosts();
            Toast.makeText(MainActivity.this, isHausa ? "Yare ya koma Hausa" : "Language switched to English", Toast.LENGTH_SHORT).show();
        });

        // Toggle personalization
        switchPersonalization.setOnCheckedChangeListener((buttonView, isChecked) -> {
            loadPosts(); // Reload with filtering/sorting simulated
            Toast.makeText(MainActivity.this, isHausa ? "An canza tsarin abinci!" : "Feed settings updated!", Toast.LENGTH_SHORT).show();
        });

        // FAB to add new post
        fabAddPost.setOnClickListener(v -> showAddPostDialog());

        // Setup toolbar click or extra icon to show Profile
        tvAppTitle.setOnClickListener(v -> showProfileBottomSheet());
    }

    private void loadStories() {
        storyList.clear();
        if (isHausa) {
            storyList.add(new Story(1, "Aliyu", "", true));
            storyList.add(new Story(2, "Fatima", "", true));
            storyList.add(new Story(3, "Musa", "", false));
            storyList.add(new Story(4, "Aisha", "", true));
            storyList.add(new Story(5, "Kabiru", "", false));
        } else {
            storyList.add(new Story(1, "Ali", "", true));
            storyList.add(new Story(2, "Fatima", "", true));
            storyList.add(new Story(3, "Moses", "", false));
            storyList.add(new Story(4, "Aisha", "", true));
            storyList.add(new Story(5, "Kabir", "", false));
        }
        storyAdapter.notifyDataSetChanged();
    }

    private void loadPosts() {
        postList.clear();
        List<Post> saved = dbHelper.getAllPosts();

        if (saved.isEmpty()) {
            // Seed default mock items if empty
            if (isHausa) {
                dbHelper.addPost(new Post(1, "Aminu Kano", "@aminu_kano", "Barka da asuba daukacin abokan zumunta na wannan manhaja! Fatan kowa yana cikin koshin lafiya.", System.currentTimeMillis() - 3600000, 15, 4));
                dbHelper.addPost(new Post(2, "Zainab Aliyu", "@zeenat_ali", "Idan kana son samun farin ciki, ka kyautata wa dangi da makwabta yadda ya kamata.", System.currentTimeMillis() - 7200000, 24, 9));
                
                // One decorative post with background color hex
                Post colorPost = new Post(3, "Umar Faruk", "@faruk_umar", "Sada Zumunta mabuɗin alheri ne! Gaisuwa gareku baki daya.", System.currentTimeMillis() - 14400000, 42, 11);
                colorPost.setImageBgColorHex("#1E88E5");
                dbHelper.addPost(colorPost);
            } else {
                dbHelper.addPost(new Post(1, "Aminu Kano", "@aminu_kano", "Good morning to all friends on this wonderful connection app! Wishing everyone a beautiful day.", System.currentTimeMillis() - 3600000, 15, 4));
                dbHelper.addPost(new Post(2, "Zainab Aliyu", "@zeenat_ali", "If you want to find peace, spread love and strengthen family ties with kindness.", System.currentTimeMillis() - 7200000, 24, 9));
                
                Post colorPost = new Post(3, "Umar Faruk", "@faruk_umar", "Sada Zumunta is the key to blessings and unity!", System.currentTimeMillis() - 14400000, 42, 11);
                colorPost.setImageBgColorHex("#1E88E5");
                dbHelper.addPost(colorPost);
            }
            saved = dbHelper.getAllPosts();
        }

        // Apply personalization simulation: if checked, put pinned or high-like posts first
        if (switchPersonalization.isChecked()) {
            // Sort by likes as "personalized interest score"
            saved.sort((p1, p2) -> Integer.compare(p2.getLikesCount(), p1.getLikesCount()));
        }

        postList.addAll(saved);
        postAdapter.notifyDataSetChanged();
    }

    private void showAddPostDialog() {
        // Create bottom sheet dialog for inputting a new post
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        
        // Setup layout for add post
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(48, 48, 48, 48);
        container.setBackgroundColor(android.graphics.Color.WHITE);

        TextView title = new TextView(this);
        title.setText(isHausa ? "Sanya Sabon Kalami 📝" : "Create New Post 📝");
        title.setTextSize(18sp);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        title.setPadding(0, 0, 0, 32);
        container.addView(title);

        EditText etContent = new EditText(this);
        etContent.setHint(isHausa ? "Mene ne ke ranka yanzu?" : "What's on your mind?");
        etContent.setMinLines(3);
        etContent.setGravity(android.view.Gravity.TOP);
        container.addView(etContent);

        // Visual background choices
        TextView colorLabel = new TextView(this);
        colorLabel.setText(isHausa ? "Zaɓi kalar bango (Kamar Facebook)" : "Choose background color (FB style)");
        colorLabel.setPadding(0, 24, 0, 12);
        container.addView(colorLabel);

        // Support choosing solid backgrounds
        final String[] chosenColor = { "" };
        LinearLayout colorRow = new LinearLayout(this);
        colorRow.setOrientation(LinearLayout.HORIZONTAL);
        colorRow.setPadding(0, 0, 0, 32);

        String[] colors = { "", "#D32F2F", "#1976D2", "#388E3C", "#7B1FA2" };
        for (String c : colors) {
            View colorCircle = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(64, 64);
            params.setMargins(0, 0, 16, 0);
            colorCircle.setLayoutParams(params);
            if (c.isEmpty()) {
                colorCircle.setBackgroundColor(android.graphics.Color.LTGRAY);
            } else {
                colorCircle.setBackgroundColor(android.graphics.Color.parseColor(c));
            }
            colorCircle.setOnClickListener(v -> {
                chosenColor[0] = c;
                Toast.makeText(MainActivity.this, isHausa ? "An zaɓi kalar bango!" : "Background color selected!", Toast.LENGTH_SHORT).show();
            });
            colorRow.addView(colorCircle);
        }
        container.addView(colorRow);

        Button btnSubmit = new Button(this);
        btnSubmit.setText(isHausa ? "Sanya Kalami" : "Publish Post");
        btnSubmit.setBackgroundColor(android.graphics.Color.parseColor("#1877F2"));
        btnSubmit.setTextColor(android.graphics.Color.WHITE);
        btnSubmit.setOnClickListener(v -> {
            String text = etContent.getText().toString().trim();
            if (text.isEmpty()) {
                Toast.makeText(MainActivity.this, isHausa ? "Rubuta wani abu da farko!" : "Please write something first!", Toast.LENGTH_SHORT).show();
                return;
            }

            Profile user = dbHelper.getProfile();
            String name = (user != null) ? user.getName() : "Sada User";
            String handle = (user != null) ? user.getUsername() : "@sada_user";

            Post newPost = new Post(0, name, handle, text, System.currentTimeMillis(), 0, 0);
            if (!chosenColor[0].isEmpty()) {
                newPost.setImageBgColorHex(chosenColor[0]);
            }

            dbHelper.addPost(newPost);
            loadPosts();
            dialog.dismiss();
            Toast.makeText(MainActivity.this, isHausa ? "Kalami ya rabu cikin nasara! 🚀" : "Successfully published! 🚀", Toast.LENGTH_SHORT).show();
        });
        container.addView(btnSubmit);

        dialog.setContentView(container);
        dialog.show();
    }

    private void showProfileBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        
        // Build Profile layout dynamically matching SadaMainScreen profile editing card
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 48, 48, 48);
        layout.setBackgroundColor(android.graphics.Color.WHITE);

        Profile user = dbHelper.getProfile();
        if (user == null) {
            user = new Profile(1, "@sada_user", "Abokin Zumunta", "Barka da zuwa!");
        }

        TextView title = new TextView(this);
        title.setText(isHausa ? "Asusunka (Your Profile)" : "Your Profile");
        title.setTextSize(20sp);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        title.setPadding(0, 0, 0, 16);
        layout.addView(title);

        TextView nameLabel = new TextView(this);
        nameLabel.setText(isHausa ? "Suna: " + user.getName() : "Name: " + user.getName());
        nameLabel.setTextSize(16sp);
        nameLabel.setPadding(0, 0, 0, 8);
        layout.addView(nameLabel);

        TextView handleLabel = new TextView(this);
        handleLabel.setText(user.getUsername());
        handleLabel.setTextSize(14sp);
        handleLabel.setTextColor(android.graphics.Color.GRAY);
        handleLabel.setPadding(0, 0, 0, 16);
        layout.addView(handleLabel);

        TextView bioLabel = new TextView(this);
        bioLabel.setText(isHausa ? "Tarihi (Bio):\n" + user.getBio() : "Bio:\n" + user.getBio());
        bioLabel.setTextSize(14sp);
        bioLabel.setPadding(0, 0, 0, 32);
        layout.addView(bioLabel);

        // Edit profile fields inputs
        EditText etEditName = new EditText(this);
        etEditName.setHint(isHausa ? "Gyara Suna" : "Edit Name");
        etEditName.setText(user.getName());
        layout.addView(etEditName);

        EditText etEditBio = new EditText(this);
        etEditBio.setHint(isHausa ? "Gyara Tarihi" : "Edit Bio");
        etEditBio.setText(user.getBio());
        layout.addView(etEditBio);

        Button btnSave = new Button(this);
        btnSave.setText(isHausa ? "Ajiye Canje-canje" : "Save Changes");
        btnSave.setBackgroundColor(android.graphics.Color.parseColor("#1877F2"));
        btnSave.setTextColor(android.graphics.Color.WHITE);
        
        Profile finalUser = user;
        btnSave.setOnClickListener(v -> {
            String newName = etEditName.getText().toString().trim();
            String newBio = etEditBio.getText().toString().trim();

            if (newName.isEmpty()) {
                Toast.makeText(MainActivity.this, isHausa ? "Suna ba zai iya zama babu komai ba!" : "Name cannot be empty!", Toast.LENGTH_SHORT).show();
                return;
            }

            finalUser.setName(newName);
            finalUser.setBio(newBio);
            dbHelper.saveProfile(finalUser);
            
            dialog.dismiss();
            loadPosts(); // Refresh authors in list
            Toast.makeText(MainActivity.this, isHausa ? "An ajiye asusu cikin nasara!" : "Profile updated successfully!", Toast.LENGTH_SHORT).show();
        });
        layout.addView(btnSave);

        // Log out button
        Button btnLogout = new Button(this);
        btnLogout.setText(isHausa ? "Fita daga Asusu" : "Log Out");
        btnLogout.setBackgroundColor(android.graphics.Color.parseColor("#D32F2F"));
        btnLogout.setTextColor(android.graphics.Color.WHITE);
        btnLogout.setOnClickListener(v -> {
            sharedPrefs.edit().putBoolean("is_logged_in", false).apply();
            dialog.dismiss();

            try {
                Class<?> authActivityClass = Class.forName("com.example.activities.AuthActivity");
                Intent intent = new Intent(MainActivity.this, authActivityClass);
                startActivity(intent);
                finish();
            } catch (ClassNotFoundException e) {
                Toast.makeText(MainActivity.this, "AuthActivity not found!", Toast.LENGTH_LONG).show();
            }
        });
        
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.setMargins(0, 16, 0, 0);
        btnLogout.setLayoutParams(lp);
        layout.addView(btnLogout);

        dialog.setContentView(layout);
        dialog.show();
    }
}
