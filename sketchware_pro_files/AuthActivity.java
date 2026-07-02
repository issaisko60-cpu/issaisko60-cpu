package com.example.activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.db.DatabaseHelper;
import com.example.models.Profile;
import com.example.utils.NetworkUtils;

public class AuthActivity extends AppCompatActivity {

    private SharedPreferences sharedPrefs;
    private DatabaseHelper dbHelper;
    private boolean isHausa = true;

    // View declarations
    private LinearLayout layoutCheckingNetwork;
    private LinearLayout layoutOffline;
    private ScrollView scrollAuth;

    private TextView tvCheckingNetText;
    private TextView tvOfflineTitle;
    private TextView tvOfflineDesc;
    private Button btnRetryConn;
    private Button btnBypassConn;

    // Login views
    private LinearLayout cardLogin;
    private TextView tvLoginErr;
    private EditText etLoginContact;
    private EditText etLoginPassword;
    private Button btnLoginSubmit;
    private TextView tvGoToSignup;

    // Signup views
    private LinearLayout cardSignup;
    private TextView tvSignupErr;
    private EditText etSignupName;
    private EditText etSignupContact;
    private EditText etSignupAge;
    private RadioGroup rgGender;
    private RadioButton rbMale;
    private RadioButton rbFemale;
    private EditText etSignupPassword;
    private Button btnSignupSubmit;
    private TextView tvGoToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Resolve layout ID safely
        int layoutId = getResources().getIdentifier("activity_auth", "layout", getPackageName());
        setContentView(layoutId);

        sharedPrefs = getSharedPreferences("SadaPrefs", Context.MODE_PRIVATE);
        dbHelper = new DatabaseHelper(this);
        isHausa = sharedPrefs.getBoolean("is_hausa", true);

        // Initialize views
        initViews();

        // Setup event listeners
        setupListeners();

        // 1. Check if already logged in
        if (sharedPrefs.getBoolean("is_logged_in", false)) {
            navigateToMain();
            return;
        }

        // 2. Start Network Checking flow
        performNetworkCheck();
    }

    private void initViews() {
        String pkg = getPackageName();

        layoutCheckingNetwork = findViewById(getResources().getIdentifier("layout_checking_network", "id", pkg));
        layoutOffline = findViewById(getResources().getIdentifier("layout_offline", "id", pkg));
        scrollAuth = findViewById(getResources().getIdentifier("scroll_auth", "id", pkg));

        tvCheckingNetText = findViewById(getResources().getIdentifier("tv_checking_net_text", "id", pkg));
        tvOfflineTitle = findViewById(getResources().getIdentifier("tv_offline_title", "id", pkg));
        tvOfflineDesc = findViewById(getResources().getIdentifier("tv_offline_desc", "id", pkg));
        btnRetryConn = findViewById(getResources().getIdentifier("btn_retry_conn", "id", pkg));
        btnBypassConn = findViewById(getResources().getIdentifier("btn_bypass_conn", "id", pkg));

        cardLogin = findViewById(getResources().getIdentifier("card_login", "id", pkg));
        tvLoginErr = findViewById(getResources().getIdentifier("tv_login_err", "id", pkg));
        etLoginContact = findViewById(getResources().getIdentifier("et_login_contact", "id", pkg));
        etLoginPassword = findViewById(getResources().getIdentifier("et_login_password", "id", pkg));
        btnLoginSubmit = findViewById(getResources().getIdentifier("btn_login_submit", "id", pkg));
        tvGoToSignup = findViewById(getResources().getIdentifier("tv_go_to_signup", "id", pkg));

        cardSignup = findViewById(getResources().getIdentifier("card_signup", "id", pkg));
        tvSignupErr = findViewById(getResources().getIdentifier("tv_signup_err", "id", pkg));
        etSignupName = findViewById(getResources().getIdentifier("et_signup_name", "id", pkg));
        etSignupContact = findViewById(getResources().getIdentifier("et_signup_contact", "id", pkg));
        etSignupAge = findViewById(getResources().getIdentifier("et_signup_age", "id", pkg));
        rgGender = findViewById(getResources().getIdentifier("rg_gender", "id", pkg));
        rbMale = findViewById(getResources().getIdentifier("rb_male", "id", pkg));
        rbFemale = findViewById(getResources().getIdentifier("rb_female", "id", pkg));
        etSignupPassword = findViewById(getResources().getIdentifier("et_signup_password", "id", pkg));
        btnSignupSubmit = findViewById(getResources().getIdentifier("btn_signup_submit", "id", pkg));
        tvGoToLogin = findViewById(getResources().getIdentifier("tv_go_to_login", "id", pkg));

        updateLanguageUI();
    }

    private void updateLanguageUI() {
        if (isHausa) {
            tvCheckingNetText.setText("Muna duba haɗin yanar gizo...");
            tvOfflineTitle.setText("Babu Haɗin Intanet");
            tvOfflineDesc.setText("Sada Zumunta yana buƙatar haɗin intanet domin gudanar da aiki. Da Allah duba saitunan intanet.");
            btnRetryConn.setText("Sake Gwada Haɗi");
            btnBypassConn.setText("Fara a Haka (Offline)");

            etLoginContact.setHint("Lambar Waya ko Imel");
            etLoginPassword.setHint("Kalmar Sirri");
            btnLoginSubmit.setText("Shiga Yanzu 🔑");
            tvGoToSignup.setText("Babu asusu? Buɗe sabon asusu");

            etSignupName.setHint("Cikakken Suna");
            etSignupContact.setHint("Lambar Waya ko Imel");
            etSignupAge.setHint("Shekaru");
            btnSignupSubmit.setText("Buɗe Asusu 🚀");
            tvGoToLogin.setText("Kuna da asusu riga? Shiga asusunka");
            rbMale.setText("Namiji");
            rbFemale.setText("Mace");
        } else {
            tvCheckingNetText.setText("Checking internet connection...");
            tvOfflineTitle.setText("No Internet Connection");
            tvOfflineDesc.setText("Sada Zumunta requires an internet connection to function properly. Please verify your data/WiFi settings.");
            btnRetryConn.setText("Retry Connection");
            btnBypassConn.setText("Skip and Start Offline");

            etLoginContact.setHint("Phone Number or Email");
            etLoginPassword.setHint("Password");
            btnLoginSubmit.setText("Log In Now 🔑");
            tvGoToSignup.setText("Don't have an account? Sign Up");

            etSignupName.setHint("Full Name");
            etSignupContact.setHint("Phone Number or Email");
            etSignupAge.setHint("Age");
            btnSignupSubmit.setText("Register Now 🚀");
            tvGoToLogin.setText("Already have an account? Log In");
            rbMale.setText("Male");
            rbFemale.setText("Female");
        }
    }

    private void setupListeners() {
        btnRetryConn.setOnClickListener(v -> performNetworkCheck());
        btnBypassConn.setOnClickListener(v -> showAuthView());

        // Toggle Login -> Signup
        tvGoToSignup.setOnClickListener(v -> {
            cardLogin.setVisibility(View.GONE);
            cardSignup.setVisibility(View.VISIBLE);
        });

        // Toggle Signup -> Login
        tvGoToLogin.setOnClickListener(v -> {
            cardSignup.setVisibility(View.GONE);
            cardLogin.setVisibility(View.VISIBLE);
        });

        // Login Submission
        btnLoginSubmit.setOnClickListener(v -> handleLogin());

        // Signup Submission
        btnSignupSubmit.setOnClickListener(v -> handleSignup());
    }

    private void performNetworkCheck() {
        layoutCheckingNetwork.setVisibility(View.VISIBLE);
        layoutOffline.setVisibility(View.GONE);
        scrollAuth.setVisibility(View.GONE);

        // Simulated asynchronous network verification (1.5 seconds)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            boolean available = NetworkUtils.isInternetAvailable(AuthActivity.this);
            if (available) {
                showAuthView();
            } else {
                layoutCheckingNetwork.setVisibility(View.GONE);
                layoutOffline.setVisibility(View.VISIBLE);
            }
        }, 1500);
    }

    private void showAuthView() {
        layoutCheckingNetwork.setVisibility(View.GONE);
        layoutOffline.setVisibility(View.GONE);
        scrollAuth.setVisibility(View.VISIBLE);
    }

    private void handleLogin() {
        String contact = etLoginContact.getText().toString().trim();
        String password = etLoginPassword.getText().toString().trim();

        if (contact.isEmpty() || password.isEmpty()) {
            showLoginError(isHausa ? "Cika duka filayen da Allah!" : "Please fill in all fields!");
            return;
        }

        // Check if there is a saved local user profile
        Profile localUser = dbHelper.getProfile();
        if (localUser != null) {
            String savedContact = sharedPrefs.getString("user_contact", "");
            String savedPassword = sharedPrefs.getString("user_password", "");

            if (contact.equals(savedContact) && password.equals(savedPassword)) {
                completeLogin();
            } else {
                showLoginError(isHausa ? "Kalmar sirri ko lamba bata daidai ba!" : "Invalid contact details or password!");
            }
        } else {
            // For first-run fallback without signup, simulate an account
            sharedPrefs.edit()
                .putString("user_contact", contact)
                .putString("user_password", password)
                .apply();

            Profile defaultProfile = new Profile(1, "sada_user", "Sada Aboki", "Barka da zuwa Sada Zumunta!");
            dbHelper.saveProfile(defaultProfile);
            completeLogin();
        }
    }

    private void handleSignup() {
        String name = etSignupName.getText().toString().trim();
        String contact = etSignupContact.getText().toString().trim();
        String ageStr = etSignupAge.getText().toString().trim();
        String password = etSignupPassword.getText().toString().trim();

        if (name.isEmpty() || contact.isEmpty() || ageStr.isEmpty() || password.isEmpty()) {
            showSignupError(isHausa ? "Da Allah cika duka filaye!" : "Please fill in all registration fields!");
            return;
        }

        if (password.length() < 4) {
            showSignupError(isHausa ? "Kalmar sirri dole ya kai haruffa 4!" : "Password must be at least 4 characters!");
            return;
        }

        // Determine gender selection
        int selectedId = rgGender.getCheckedRadioButtonId();
        String gender = isHausa ? "Namiji" : "Male";
        String pkg = getPackageName();
        if (selectedId == getResources().getIdentifier("rb_female", "id", pkg)) {
            gender = isHausa ? "Mace" : "Female";
        }

        // Save credentials to Shared Preferences
        sharedPrefs.edit()
            .putString("user_contact", contact)
            .putString("user_password", password)
            .apply();

        // Create & save local Profile using SQLite DatabaseHelper
        String handle = "@" + name.toLowerCase().replace(" ", "_");
        String bio = isHausa ? "Mamba na Sada Zumunta! Shekaru: " + ageStr : "Sada Zumunta Member! Age: " + ageStr;
        Profile newProfile = new Profile(1, handle, name, bio);
        dbHelper.saveProfile(newProfile);

        completeLogin();
    }

    private void showLoginError(String err) {
        tvLoginErr.setText(err);
        tvLoginErr.setVisibility(View.VISIBLE);
    }

    private void showSignupError(String err) {
        tvSignupErr.setText(err);
        tvSignupErr.setVisibility(View.VISIBLE);
    }

    private void completeLogin() {
        sharedPrefs.edit().putBoolean("is_logged_in", true).apply();
        Toast.makeText(this, isHausa ? "Barka da shigowa!" : "Welcome back!", Toast.LENGTH_SHORT).show();
        navigateToMain();
    }

    private void navigateToMain() {
        // Find main activity safely
        try {
            Class<?> mainActivityClass = Class.forName("com.example.activities.MainActivity");
            Intent intent = new Intent(this, mainActivityClass);
            startActivity(intent);
            finish();
        } catch (ClassNotFoundException e) {
            Toast.makeText(this, "MainActivity not found!", Toast.LENGTH_LONG).show();
        }
    }
}
