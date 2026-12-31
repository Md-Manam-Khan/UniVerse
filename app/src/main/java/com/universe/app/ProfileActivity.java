package com.universe.app;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import java.util.Map;
public class ProfileActivity extends BaseActivity 
{
    private TextView profileHeaderTextView;
    private TextView nameTextView;
    private TextView contactTextView;
    private TextView uidTextView;
    private TextView cgpaTextView;
    private TextView storyTextView;
    private ImageView profileImageView;
    private Switch saveLoginSwitch;
    private String currentUserName;
    private String currentUserProfileKey;
    private String profileKey;
    private String name;
    private String userId;
    private String story;
    private String photo;
    private String contact;
    private String roll;
    private String semester;
    private String cgpa;
    private String cgpaVisible;
    @Override
    protected void onCreate(Bundle savedInstanceState) 
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        name = getIntent().getStringExtra("name");
        story = getIntent().getStringExtra("story");
        userId = getIntent().getStringExtra("userId");
        photo = getIntent().getStringExtra("photo");
        contact = getIntent().getStringExtra("contact");
        roll = getIntent().getStringExtra("roll");
        semester = getIntent().getStringExtra("semester");
        cgpa = getIntent().getStringExtra("cgpa");
        cgpaVisible = getIntent().getStringExtra("cgpaVisible");
        profileKey = getIntent().getStringExtra("profileKey");
        currentUserName = getIntent().getStringExtra("currentUserName");
        currentUserProfileKey = getIntent().getStringExtra("currentUserProfileKey");
        if (currentUserProfileKey == null || currentUserProfileKey.isEmpty()) 
        {
            currentUserProfileKey = new AuthManager().getCurrentUid();
        }
        profileHeaderTextView = findViewById(R.id.profileHeaderTextView);
        nameTextView = findViewById(R.id.nameTextView);
        contactTextView = findViewById(R.id.contactTextView);
        uidTextView = findViewById(R.id.uidTextView);
        cgpaTextView = findViewById(R.id.cgpaTextView);
        storyTextView = findViewById(R.id.storyTextView);
        profileImageView = findViewById(R.id.profileImageView);
        saveLoginSwitch = findViewById(R.id.saveLoginSwitch);
        Button logoutButton = findViewById(R.id.logoutButton);
        Button chatButton = findViewById(R.id.chatButton);
        showProfile();
        AuthManager authManager = new AuthManager();
        LocalDataManager localData = new LocalDataManager(this);
        if (isSelf()) 
        {
            chatButton.setVisibility(View.GONE);
            logoutButton.setVisibility(View.VISIBLE);
            saveLoginSwitch.setVisibility(View.VISIBLE);
            String currentUid = authManager.getCurrentUid();
            if (currentUid != null) 
            {
                saveLoginSwitch.setChecked(localData.isSaveLoginEnabled(currentUid));
                saveLoginSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> localData.setSaveLoginEnabled(currentUid, isChecked));
            }
        }
        else 
        {
            logoutButton.setVisibility(View.GONE);
            saveLoginSwitch.setVisibility(View.GONE);
        }
        logoutButton.setOnClickListener(v -> {
            authManager.signOut();
            Intent intent = new Intent(ProfileActivity.this, SplashActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
        chatButton.setOnClickListener(v -> {
            if (profileKey == null || isSelf()) 
            {
                return;
            }
            Intent intent = new Intent(ProfileActivity.this, ChatActivity.class);
            intent.putExtra("userType", getIntent().getStringExtra("userType"));
            intent.putExtra("otherUserProfileKey", profileKey);
            intent.putExtra("profileName", name);
            intent.putExtra("otherUserName", name);
            if (currentUserName != null) 
            {
                intent.putExtra("currentUserName", currentUserName);
            }
            if (currentUserProfileKey != null) 
            {
                intent.putExtra("currentUserProfileKey", currentUserProfileKey);
            }
            startActivity(intent);
        });
        new FirebaseManager().fetchProfileByUid(profileKey, new FirebaseManager.ProfileListener() 
        {
            @Override
            public void onResult(Map<String, String> profile) 
            {
                if (profile == null) 
                {
                    return;
                }
                name = profile.get("name");
                story = profile.get("story");
                userId = profile.get("userId");
                photo = profile.get("photo");
                contact = profile.get("contact");
                roll = profile.get("roll");
                semester = profile.get("semester");
                cgpa = profile.get("cgpa");
                cgpaVisible = profile.get("cgpaVisible");
                showProfile();
            }
            @Override
            public void onError() 
            {
            }
        });
    }
    private boolean isSelf()
    {
        return profileKey != null && profileKey.equals(currentUserProfileKey);
    }
    private void showProfile() 
    {
        profileHeaderTextView.setText(StudentInfo.profileHeader(userId, semester));
        nameTextView.setText("Full name: " + displayValue(name));
        contactTextView.setText("Contact number: " + displayValue(contact));
        uidTextView.setText("UID: " + displayValue(roll));
        storyTextView.setText("Bio: " + displayValue(story));
        boolean showCgpa = cgpa != null && !cgpa.trim().isEmpty() && (isSelf() || "true".equalsIgnoreCase(cgpaVisible));
        if (showCgpa) 
        {
            cgpaTextView.setText("CGPA: " + cgpa.trim());
            cgpaTextView.setVisibility(View.VISIBLE);
        }
        else 
        {
            cgpaTextView.setVisibility(View.GONE);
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
    private String displayValue(String value)
    {
        if (value == null || value.trim().isEmpty())
        {
            return "-";
        }
        return value.trim();
    }
}
