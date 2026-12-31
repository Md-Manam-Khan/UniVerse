package com.universe.app;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import java.util.Collections;
import java.util.Map;
public class ProfileEditActivity extends BaseActivity 
{
    private EditText nameEditText;
    private EditText storyEditText;
    private EditText userIdEditText;
    private ImageView profileImageView;
    private LocalDataManager dataManager;
    private FirebaseManager firebaseManager;
    private AuthManager authManager;
    private String profileKey;
    private String photo = "";
    private ActivityResultLauncher<String> imagePicker;
    @Override
    protected void onCreate(Bundle savedInstanceState) 
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_edit);
        profileKey = getIntent().getStringExtra("profileKey");
        dataManager = new LocalDataManager(this);
        firebaseManager = new FirebaseManager();
        authManager = new AuthManager();
        nameEditText = findViewById(R.id.editNameEditText);
        storyEditText = findViewById(R.id.editStoryEditText);
        userIdEditText = findViewById(R.id.userIdEditText);
        profileImageView = findViewById(R.id.profileImageView);
        Button backButton = findViewById(R.id.backButton);
        Button editPasswordButton = findViewById(R.id.editPasswordButton);
        Button pickPhotoButton = findViewById(R.id.pickPhotoButton);
        Button saveButton = findViewById(R.id.saveButton);
        imagePicker = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null)
            {
                handleImagePick(uri);
            }
        });
        loadProfile();
        backButton.setOnClickListener(v -> finish());
        pickPhotoButton.setOnClickListener(v -> imagePicker.launch("image/*"));
        editPasswordButton.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileEditActivity.this, ChangePasswordActivity.class);
            intent.putExtra("profileKey", profileKey);
            intent.putExtra("userType", getIntent().getStringExtra("userType"));
            startActivity(intent);
        });
        saveButton.setOnClickListener(v -> {
            String name = nameEditText.getText().toString().trim();
            String story = storyEditText.getText().toString().trim();
            String userId = userIdEditText.getText().toString().trim();
            if (name.isEmpty() || story.isEmpty() || userId.isEmpty()) 
            {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!UserIdValidator.isValid(userId)) 
            {
                Toast.makeText(this, "User ID must be 3 to 30 letters, numbers, spaces, underscores or dots", Toast.LENGTH_SHORT).show();
                return;
            }
            if (name.length() > FirebaseManager.MAX_NAME_LENGTH || story.length() > FirebaseManager.MAX_STORY_LENGTH) 
            {
                Toast.makeText(this, "Name or bio is too long", Toast.LENGTH_SHORT).show();
                return;
            }
            if (profileKey == null || profileKey.isEmpty() || !profileKey.equals(authManager.getCurrentUid())) 
            {
                Toast.makeText(this, "Profile not found", Toast.LENGTH_SHORT).show();
                return;
            }
            saveButton.setEnabled(false);
            saveProfile(saveButton, name, story, userId);
        });
    }
    private void handleImagePick(Uri uri) 
    {
        new Thread(() -> {
            Bitmap bitmap = ImageUtils.loadScaledBitmap(this, uri, 256);
            if (bitmap == null)
            {
                runOnUiThread(() -> Toast.makeText(this, "Could not load image", Toast.LENGTH_SHORT).show());
                return;
            }
            String encoded = ImageUtils.encode(bitmap, 65);
            if (encoded.length() > FirebaseManager.MAX_PHOTO_LENGTH)
            {
                encoded = ImageUtils.encode(bitmap, 40);
            }
            if (encoded.length() > FirebaseManager.MAX_PHOTO_LENGTH)
            {
                runOnUiThread(() -> Toast.makeText(this, "Image is too large", Toast.LENGTH_SHORT).show());
                return;
            }
            final String finalPhoto = encoded;
            runOnUiThread(() -> {
                photo = finalPhoto;
                profileImageView.setImageBitmap(bitmap);
            });
        }).start();
    }
    private void loadProfile() 
    {
        showProfile(dataManager.getProfileByKey(profileKey));
        firebaseManager.fetchProfileByUid(profileKey, new FirebaseManager.ProfileListener() 
        {
            @Override
            public void onResult(Map<String, String> profile) 
            {
                if (profile == null) 
                {
                    return;
                }
                dataManager.importProfiles(Collections.singletonList(profile));
                showProfile(profile);
            }
            @Override
            public void onError() 
            {
            }
        });
    }
    private void saveProfile(Button saveButton, String name, String story, String userId) 
    {
        firebaseManager.updateProfileDetails(profileKey, name, story, userId, photo, new FirebaseManager.ActionListener() 
        {
            @Override
            public void onSuccess() 
            {
                saveButton.setEnabled(true);
                dataManager.updateProfile(profileKey, name, story, userId, photo);
                Toast.makeText(ProfileEditActivity.this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            }
            @Override
            public void onError() 
            {
                saveButton.setEnabled(true);
                Toast.makeText(ProfileEditActivity.this, "Could not update profile. Check your connection and try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void showProfile(Map<String, String> profile) 
    {
        if (profile == null) 
        {
            return;
        }
        nameEditText.setText(profile.get("name"));
        storyEditText.setText(profile.get("story"));
        userIdEditText.setText(profile.get("userId"));
        photo = profile.get("photo") == null ? "" : profile.get("photo");
        Bitmap bitmap = ImageUtils.decode(photo);
        if (bitmap != null) 
        {
            profileImageView.setImageBitmap(bitmap);
        }
        else 
        {
            profileImageView.setImageResource(R.drawable.ic_contact);
        }
    }
}
