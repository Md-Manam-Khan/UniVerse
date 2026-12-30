package com.universe.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;


import java.util.Collections;
import java.util.Map;

public class ProfileEditActivity extends BaseActivity {

    private EditText nameEditText;
    private EditText storyEditText;
    private EditText userIdEditText;
    private LocalDataManager dataManager;
    private FirebaseManager firebaseManager;
    private AuthManager authManager;
    private String profileKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_edit);

        profileKey = getIntent().getStringExtra("profileKey");
        dataManager = new LocalDataManager(this);
        firebaseManager = new FirebaseManager();
        authManager = new AuthManager();

        nameEditText = findViewById(R.id.editNameEditText);
        storyEditText = findViewById(R.id.editStoryEditText);
        userIdEditText = findViewById(R.id.userIdEditText);
        Button backButton = findViewById(R.id.backButton);
        Button editPasswordButton = findViewById(R.id.editPasswordButton);
        Button saveButton = findViewById(R.id.saveButton);

        loadProfile();

        backButton.setOnClickListener(v -> {
            finish();
        });

        editPasswordButton.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileEditActivity.this, ChangePasswordActivity.class);
            intent.putExtra("profileKey", profileKey);
            intent.putExtra("userType", getIntent().getStringExtra("userType"));
            startActivity(intent);
        });

        saveButton.setOnClickListener(v -> {
            String name = nameEditText.getText().toString().trim();
            String story = storyEditText.getText().toString().trim();

            if (name.isEmpty() || story.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            if (name.length() > FirebaseManager.MAX_NAME_LENGTH || story.length() > FirebaseManager.MAX_STORY_LENGTH) {
                Toast.makeText(this, "Name or bio is too long", Toast.LENGTH_SHORT).show();
                return;
            }
            if (profileKey == null || profileKey.isEmpty() || !profileKey.equals(authManager.getCurrentUid())) {
                Toast.makeText(this, "Profile not found", Toast.LENGTH_SHORT).show();
                return;
            }
            saveButton.setEnabled(false);
            saveProfile(saveButton, name, story);
        });
    }

    private void loadProfile() {
        showProfile(dataManager.getProfileByKey(profileKey));
        firebaseManager.fetchProfileByUid(profileKey, new FirebaseManager.ProfileListener() {
            @Override
            public void onResult(Map<String, String> profile) {
                if (profile == null) {
                    return;
                }
                dataManager.importProfiles(Collections.singletonList(profile));
                showProfile(profile);
            }

            @Override
            public void onError() {
            }
        });
    }

    private void saveProfile(Button saveButton, String name, String story) {
        firebaseManager.updateProfileInfo(profileKey, name, story, new FirebaseManager.ActionListener() {
            @Override
            public void onSuccess() {
                saveButton.setEnabled(true);
                dataManager.updateProfile(profileKey, name, story);
                Toast.makeText(ProfileEditActivity.this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError() {
                saveButton.setEnabled(true);
                Toast.makeText(ProfileEditActivity.this, "Could not update profile. Check your connection and try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showProfile(Map<String, String> profile) {
        if (profile != null) {
            nameEditText.setText(profile.get("name"));
            storyEditText.setText(profile.get("story"));
            if (userIdEditText != null) {
                userIdEditText.setText(profile.get("userId"));
            }
        }
    }
}
