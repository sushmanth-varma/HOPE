//package com.SIMATS.hope;
//
//import android.app.Activity;
//import android.app.AlertDialog;
//import android.content.Intent;
//import android.content.SharedPreferences;
//import android.graphics.Bitmap;
//import android.graphics.BitmapFactory;
//import android.net.Uri;
//import android.os.Bundle;
//import android.provider.MediaStore;
//import android.text.Editable;
//import android.text.TextWatcher;
//import android.view.View;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.ImageView;
//import android.widget.LinearLayout;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.annotation.Nullable;
//import androidx.appcompat.app.AppCompatActivity;
//
//import com.bumptech.glide.Glide;
//
//import java.io.File;
//import java.io.FileOutputStream;
//import java.io.IOException;
//import java.io.InputStream;
//import java.io.OutputStream;
//
//public class SettingsActivity extends AppCompatActivity {
//
//    private static final int PICK_IMAGE_REQUEST = 1;
//    private static final String PREFS_NAME = "UserPrefs";
//    private static final String KEY_USER_ID = "user_id";
//    private static final String KEY_USER_NAME = "user_name";
//    private static final String KEY_PROFILE_PHOTO_PATH = "profile_photo_path";
//    private static final String KEY_USER_ROLE = "user_role";
//
//    private ImageView ivBack, ivProfile, ivEditPhoto;
//    private EditText etUserName;
//    private TextView tvUserRole;
//    private Button btnSaveProfile, btnLogout;
//    private LinearLayout layoutChangePassword, layoutMyDonations, layoutHelpSupport;
//
//    private Uri profileImageUri;
//    private String originalName;
//    private boolean changesMade = false;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_settings);
//
//        initializeViews();
//        loadUserData();
//        setupClickListeners();
//        setupTextWatcher();
//    }
//
//    private void initializeViews() {
//        ivBack = findViewById(R.id.ivBack);
//        ivProfile = findViewById(R.id.ivProfile);
//        ivEditPhoto = findViewById(R.id.ivEditPhoto);
//        etUserName = findViewById(R.id.etUserName);
//        tvUserRole = findViewById(R.id.tvUserRole);
//        btnSaveProfile = findViewById(R.id.btnSaveProfile);
//        btnLogout = findViewById(R.id.btnLogout);
//        layoutChangePassword = findViewById(R.id.layoutChangePassword);
//        layoutMyDonations = findViewById(R.id.layoutMyDonations);
//        layoutHelpSupport = findViewById(R.id.layoutHelpSupport);
//    }
//
//    private void loadUserData() {
//        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
//        String userName = prefs.getString(KEY_USER_NAME, "John Doe");
//        String profilePhotoPath = prefs.getString(KEY_PROFILE_PHOTO_PATH, null);
//        String userRole = prefs.getString(KEY_USER_ROLE, "User");
//        originalName = userName;
//
//        etUserName.setText(userName);
//        tvUserRole.setText(userRole);
//
//        // Load profile photo if exists
//        if (profilePhotoPath != null) {
//            loadImageFromStorage(profilePhotoPath);
//        }
//    }
//
//    private void loadImageFromStorage(String path) {
//        try {
//            File file = new File(path);
//            if (file.exists()) {
//                Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
//                ivProfile.setImageBitmap(bitmap);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//            Toast.makeText(this, "Failed to load profile image", Toast.LENGTH_SHORT).show();
//        }
//    }
//
//    private String saveImageToInternalStorage(Uri imageUri) {
//        try {
//            // Create directory if it doesn't exist
//            File directory = new File(getFilesDir(), "profile_images");
//            if (!directory.exists()) {
//                directory.mkdirs();
//            }
//
//            // Create file name
//            String fileName = "profile_" + System.currentTimeMillis() + ".jpg";
//            File file = new File(directory, fileName);
//
//            // Copy the image
//            InputStream inputStream = getContentResolver().openInputStream(imageUri);
//            OutputStream outputStream = new FileOutputStream(file);
//
//            byte[] buffer = new byte[1024];
//            int length;
//            while ((length = inputStream.read(buffer)) > 0) {
//                outputStream.write(buffer, 0, length);
//            }
//
//            inputStream.close();
//            outputStream.close();
//
//            return file.getAbsolutePath();
//        } catch (IOException e) {
//            e.printStackTrace();
//            Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
//            return null;
//        }
//    }
//
//    private void setupClickListeners() {
//        ivBack.setOnClickListener(v -> finish());
//
//        ivEditPhoto.setOnClickListener(v -> openGallery());
//        ivProfile.setOnClickListener(v -> openGallery());
//
//        btnSaveProfile.setOnClickListener(v -> saveProfileChanges());
//
//        btnLogout.setOnClickListener(v -> showLogoutConfirmation());
//
//        layoutChangePassword.setOnClickListener(v -> {
//            startActivity(new Intent(SettingsActivity.this, ForgotPasswordActivity.class));
//        });
//
//        layoutMyDonations.setOnClickListener(v -> {
//            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
//            int userId = prefs.getInt(KEY_USER_ID, -1);
//
//            if (userId != -1) {
//                Intent intent = new Intent(SettingsActivity.this, MyDonationsActivity.class);
//                intent.putExtra("USER_ID", userId);
//                startActivity(intent);
//            } else {
//                Toast.makeText(this, "Please login to view your donations", Toast.LENGTH_SHORT).show();
//                startActivity(new Intent(this, LoginActivity.class));
//                finish();
//            }
//        });
//
//        layoutHelpSupport.setOnClickListener(v -> {
//            startActivity(new Intent(SettingsActivity.this, HelpSupportActivity.class));
//        });
//    }
//
//    private void showLogoutConfirmation() {
//        new AlertDialog.Builder(this)
//                .setTitle("Logout")
//                .setMessage("Are you sure you want to logout?")
//                .setPositiveButton("Yes", (dialog, which) -> logoutUser())
//                .setNegativeButton("No", null)
//                .show();
//    }
//
//    private void logoutUser() {
//        // Clear user data from SharedPreferences
//        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
//        SharedPreferences.Editor editor = prefs.edit();
//        editor.clear();
//        editor.apply();
//
//        // Clear profile image cache
//        clearProfileImageCache();
//
//        // Navigate to LoginActivity and clear back stack
//        Intent intent = new Intent(this, LoginActivity.class);
//        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
//                Intent.FLAG_ACTIVITY_NEW_TASK |
//                Intent.FLAG_ACTIVITY_CLEAR_TASK);
//        startActivity(intent);
//        finish();
//    }
//
//    private void clearProfileImageCache() {
//        try {
//            File directory = new File(getFilesDir(), "profile_images");
//            if (directory.exists()) {
//                File[] files = directory.listFiles();
//                if (files != null) {
//                    for (File file : files) {
//                        file.delete();
//                    }
//                }
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    private void setupTextWatcher() {
//        etUserName.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
//
//            @Override
//            public void onTextChanged(CharSequence s, int start, int before, int count) {
//                checkForChanges();
//            }
//
//            @Override
//            public void afterTextChanged(Editable s) {}
//        });
//    }
//
//    private void checkForChanges() {
//        boolean nameChanged = !etUserName.getText().toString().equals(originalName);
//        changesMade = nameChanged || profileImageUri != null;
//        btnSaveProfile.setVisibility(changesMade ? View.VISIBLE : View.GONE);
//    }
//
//    private void openGallery() {
//        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
//        startActivityForResult(intent, PICK_IMAGE_REQUEST);
//    }
//
//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//
//        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
//            profileImageUri = data.getData();
//            String imagePath = saveImageToInternalStorage(profileImageUri);
//
//            if (imagePath != null) {
//                // Save the path to SharedPreferences
//                SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
//                SharedPreferences.Editor editor = prefs.edit();
//                editor.putString(KEY_PROFILE_PHOTO_PATH, imagePath);
//                editor.apply();
//
//                loadImageFromStorage(imagePath);
//                checkForChanges();
//            }
//        }
//    }
//
//    private void saveProfileChanges() {
//        String newName = etUserName.getText().toString().trim();
//
//        // Save to SharedPreferences
//        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
//        SharedPreferences.Editor editor = prefs.edit();
//        editor.putString(KEY_USER_NAME, newName);
//
//        // Also save the image path if it was changed
//        if (profileImageUri != null) {
//            String imagePath = saveImageToInternalStorage(profileImageUri);
//            if (imagePath != null) {
//                editor.putString(KEY_PROFILE_PHOTO_PATH, imagePath);
//            }
//        }
//
//        editor.apply();
//
//        Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
//        btnSaveProfile.setVisibility(View.GONE);
//        originalName = newName;
//        changesMade = false;
//    }
//}
package com.SIMATS.hope;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class SettingsActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final String PREFS_NAME = "UserPrefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_PROFILE_PHOTO_PATH = "profile_photo_path";
    private static final String KEY_USER_ROLE = "user_role";

    private ImageView ivBack, ivProfile, ivEditPhoto;
    private EditText etUserName;
    private TextView tvUserRole;
    private Button btnSaveProfile, btnLogout;
    private LinearLayout layoutChangePassword, layoutMyDonations, layoutHelpSupport;
    private BottomNavigationView bottomNavigationView;

    private Uri profileImageUri;
    private String originalName;
    private boolean changesMade = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        initializeViews();
        setupBottomNavigation();
        loadUserData();
        setupClickListeners();
        setupTextWatcher();
    }

    private void initializeViews() {
        ivBack = findViewById(R.id.ivBack);
        ivProfile = findViewById(R.id.ivProfile);
        ivEditPhoto = findViewById(R.id.ivEditPhoto);
        etUserName = findViewById(R.id.etUserName);
        tvUserRole = findViewById(R.id.tvUserRole);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnLogout = findViewById(R.id.btnLogout);
        layoutChangePassword = findViewById(R.id.layoutChangePassword);
        layoutMyDonations = findViewById(R.id.layoutMyDonations);
        layoutHelpSupport = findViewById(R.id.layoutHelpSupport);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(SettingsActivity.this, DashboardActivity.class));
                return true;
            } else if (itemId == R.id.nav_donate) {
                startActivity(new Intent(SettingsActivity.this, DonateActivity.class));
                return true;
            } else if (itemId == R.id.nav_report) {
                startActivity(new Intent(SettingsActivity.this, ReportChildActivity.class));
                return true;
            } else if (itemId == R.id.nav_volunteer) {
                startActivity(new Intent(SettingsActivity.this, VolunteerRequestActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                // Already on profile page
                return true;
            }
            return false;
        });

        // Set profile as selected by default
        bottomNavigationView.setSelectedItemId(R.id.nav_profile);
    }

    private void loadUserData() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String userName = prefs.getString(KEY_USER_NAME, "John Doe");
        String profilePhotoPath = prefs.getString(KEY_PROFILE_PHOTO_PATH, null);
        String userRole = prefs.getString(KEY_USER_ROLE, "User");
        originalName = userName;

        etUserName.setText(userName);
        tvUserRole.setText(userRole);

        // Load profile photo if exists
        if (profilePhotoPath != null) {
            loadImageFromStorage(profilePhotoPath);
        }
    }

    private void loadImageFromStorage(String path) {
        try {
            File file = new File(path);
            if (file.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                ivProfile.setImageBitmap(bitmap);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to load profile image", Toast.LENGTH_SHORT).show();
        }
    }

    private String saveImageToInternalStorage(Uri imageUri) {
        try {
            // Create directory if it doesn't exist
            File directory = new File(getFilesDir(), "profile_images");
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // Create file name
            String fileName = "profile_" + System.currentTimeMillis() + ".jpg";
            File file = new File(directory, fileName);

            // Copy the image
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            OutputStream outputStream = new FileOutputStream(file);

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            inputStream.close();
            outputStream.close();

            return file.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());

        ivEditPhoto.setOnClickListener(v -> openGallery());
        ivProfile.setOnClickListener(v -> openGallery());

        btnSaveProfile.setOnClickListener(v -> saveProfileChanges());

        btnLogout.setOnClickListener(v -> showLogoutConfirmation());

        layoutChangePassword.setOnClickListener(v -> {
            startActivity(new Intent(SettingsActivity.this, ForgotPasswordActivity.class));
        });

        layoutMyDonations.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            int userId = prefs.getInt(KEY_USER_ID, -1);

            if (userId != -1) {
                Intent intent = new Intent(SettingsActivity.this, MyDonationsActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Please login to view your donations", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            }
        });

        layoutHelpSupport.setOnClickListener(v -> {
            startActivity(new Intent(SettingsActivity.this, HelpSupportActivity.class));
        });
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> logoutUser())
                .setNegativeButton("No", null)
                .show();
    }

    private void logoutUser() {
        // Clear user data from SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();

        // Clear profile image cache
        clearProfileImageCache();

        // Navigate to LoginActivity and clear back stack
        Intent intent = new Intent(this, WelcomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
                Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void clearProfileImageCache() {
        try {
            File directory = new File(getFilesDir(), "profile_images");
            if (directory.exists()) {
                File[] files = directory.listFiles();
                if (files != null) {
                    for (File file : files) {
                        file.delete();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupTextWatcher() {
        etUserName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                checkForChanges();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void checkForChanges() {
        boolean nameChanged = !etUserName.getText().toString().equals(originalName);
        changesMade = nameChanged || profileImageUri != null;
        btnSaveProfile.setVisibility(changesMade ? View.VISIBLE : View.GONE);
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            profileImageUri = data.getData();
            String imagePath = saveImageToInternalStorage(profileImageUri);

            if (imagePath != null) {
                // Save the path to SharedPreferences
                SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString(KEY_PROFILE_PHOTO_PATH, imagePath);
                editor.apply();

                loadImageFromStorage(imagePath);
                checkForChanges();
            }
        }
    }

    private void saveProfileChanges() {
        String newName = etUserName.getText().toString().trim();

        // Save to SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_USER_NAME, newName);

        // Also save the image path if it was changed
        if (profileImageUri != null) {
            String imagePath = saveImageToInternalStorage(profileImageUri);
            if (imagePath != null) {
                editor.putString(KEY_PROFILE_PHOTO_PATH, imagePath);
            }
        }

        editor.apply();

        Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
        btnSaveProfile.setVisibility(View.GONE);
        originalName = newName;
        changesMade = false;
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Set profile as selected when returning to this activity
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_profile);
        }
    }
}