package com.universe.app;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Switch;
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
    private EditText cgpaEditText;
    private Switch cgpaVisibleSwitch;
    private Switch saveLoginSwitch;
    private LinearLayout cgpaSection;
    private LinearLayout semesterSection;
    private Spinner semesterEditSpinner;
    private EditText semesterPasswordEditText;
    private Button updateSemesterButton;
    private ImageView profileImageView;
    private LocalDataManager dataManager;
    private FirebaseManager firebaseManager;
    private AuthManager authManager;
    private String profileKey;
    private String profileUserType = "";
    private String currentSemester = "";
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
        userIdEditText.setEnabled(false);
        cgpaEditText = findViewById(R.id.cgpaEditText);
        cgpaVisibleSwitch = findViewById(R.id.cgpaVisibleSwitch);
        saveLoginSwitch = findViewById(R.id.saveLoginSwitch);
        cgpaSection = findViewById(R.id.cgpaSection);
        semesterSection = findViewById(R.id.semesterSection);
        semesterEditSpinner = findViewById(R.id.semesterEditSpinner);
        semesterPasswordEditText = findViewById(R.id.semesterPasswordEditText);
        updateSemesterButton = findViewById(R.id.updateSemesterButton);
        profileImageView = findViewById(R.id.profileImageView);
        Button backButton = findViewById(R.id.backButton);
        Button editPasswordButton = findViewById(R.id.editPasswordButton);
        Button pickPhotoButton = findViewById(R.id.pickPhotoButton);
        Button saveButton = findViewById(R.id.saveButton);
        ArrayAdapter<String> semesterAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, new String[]{"1", "2", "3", "4", "5", "6", "7", "8"});
        semesterAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        semesterEditSpinner.setAdapter(semesterAdapter);
        imagePicker = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null)
            {
                handleImagePick(uri);
            }
        });
        String sessionUid = authManager.getCurrentUid();
        if (sessionUid != null) 
        {
            saveLoginSwitch.setChecked(dataManager.isSaveLoginEnabled(sessionUid));
            saveLoginSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> dataManager.setSaveLoginEnabled(sessionUid, isChecked));
        }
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
            if (name.isEmpty() || userId.isEmpty()) 
            {
                Toast.makeText(this, "Please enter your name and User ID", Toast.LENGTH_SHORT).show();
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
            String cgpa = "";
            boolean cgpaVisible = false;
            if ("Student".equals(profileUserType)) 
            {
                cgpa = cgpaEditText.getText().toString().trim();
                cgpaVisible = cgpaVisibleSwitch.isChecked();
                if (!cgpa.isEmpty() && !StudentInfo.isValidCgpa(cgpa)) 
                {
                    Toast.makeText(this, "CGPA must be between 0.00 and 4.00", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (cgpaVisible && cgpa.isEmpty()) 
                {
                    Toast.makeText(this, "Enter your CGPA before you show it", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            if (profileKey == null || profileKey.isEmpty() || !profileKey.equals(authManager.getCurrentUid())) 
            {
                Toast.makeText(this, "Profile not found", Toast.LENGTH_SHORT).show();
                return;
            }
            saveButton.setEnabled(false);
            saveProfile(saveButton, name, story, userId, cgpa, cgpaVisible);
        });
        updateSemesterButton.setOnClickListener(v -> {
            Object selected = semesterEditSpinner.getSelectedItem();
            String semester = selected == null ? "" : selected.toString();
            String password = semesterPasswordEditText.getText().toString();
            if (!StudentInfo.isValidSemester(semester)) 
            {
                Toast.makeText(this, "Select a semester from 1 to 8", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.isEmpty()) 
            {
                Toast.makeText(this, "Please enter your password", Toast.LENGTH_SHORT).show();
                return;
            }
            if (profileKey == null || profileKey.isEmpty() || !profileKey.equals(authManager.getCurrentUid())) 
            {
                Toast.makeText(this, "Profile not found", Toast.LENGTH_SHORT).show();
                return;
            }
            updateSemesterButton.setEnabled(false);
            authManager.reauthenticate(password, new AuthManager.AuthListener() 
            {
                @Override
                public void onSuccess() 
                {
                    firebaseManager.updateSemester(profileKey, semester, new FirebaseManager.ActionListener() 
                    {
                        @Override
                        public void onSuccess() 
                        {
                            updateSemesterButton.setEnabled(true);
                            semesterPasswordEditText.setText("");
                            currentSemester = semester;
                            dataManager.updateProfileSemester(profileKey, semester);
                            Toast.makeText(ProfileEditActivity.this, "Semester updated successfully!", Toast.LENGTH_SHORT).show();
                        }
                        @Override
                        public void onError() 
                        {
                            updateSemesterButton.setEnabled(true);
                            Toast.makeText(ProfileEditActivity.this, "Could not update semester. Check your connection and try again.", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
                @Override
                public void onError(String message) 
                {
                    updateSemesterButton.setEnabled(true);
                    Toast.makeText(ProfileEditActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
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
    private void saveProfile(Button saveButton, String name, String story, String userId, String cgpa, boolean cgpaVisible) 
    {
        firebaseManager.updateProfileDetails(profileKey, name, story, userId, photo, cgpa, cgpaVisible, new FirebaseManager.ActionListener() 
        {
            @Override
            public void onSuccess() 
            {
                saveButton.setEnabled(true);
                dataManager.updateProfile(profileKey, name, story, userId, photo, cgpa, cgpaVisible);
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
        String loadedType = profile.get("userType");
        if (loadedType != null && !loadedType.isEmpty()) 
        {
            profileUserType = loadedType;
        }
        nameEditText.setText(profile.get("name"));
        storyEditText.setText(profile.get("story"));
        userIdEditText.setText(profile.get("userId"));
        photo = profile.get("photo") == null ? "" : profile.get("photo");
        currentSemester = profile.get("semester") == null ? "" : profile.get("semester");
        boolean isStudent = "Student".equals(profileUserType);
        cgpaSection.setVisibility(isStudent ? View.VISIBLE : View.GONE);
        semesterSection.setVisibility(isStudent ? View.VISIBLE : View.GONE);
        if (isStudent) 
        {
            cgpaEditText.setText(profile.get("cgpa") == null ? "" : profile.get("cgpa"));
            cgpaVisibleSwitch.setChecked("true".equalsIgnoreCase(profile.get("cgpaVisible")));
            if (StudentInfo.isValidSemester(currentSemester)) 
            {
                semesterEditSpinner.setSelection(Integer.parseInt(currentSemester.trim()) - 1);
            }
        }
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
