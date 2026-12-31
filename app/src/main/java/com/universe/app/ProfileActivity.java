package com.universe.app;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.Map;
public class ProfileActivity extends BaseActivity 
{
    private TextView nameTextView;
    private TextView userIdTextView;
    private TextView storyTextView;
    private ImageView profileImageView;
    private String currentUserName;
    private String currentUserProfileKey;
    private String profileKey;
    private String name;
    private String userId;
    private String story;
    private String photo;
    @Override
    protected void onCreate(Bundle savedInstanceState) 
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        name = getIntent().getStringExtra("name");
        story = getIntent().getStringExtra("story");
        userId = getIntent().getStringExtra("userId");
        photo = getIntent().getStringExtra("photo");
        profileKey = getIntent().getStringExtra("profileKey");
        currentUserName = getIntent().getStringExtra("currentUserName");
        currentUserProfileKey = getIntent().getStringExtra("currentUserProfileKey");
        if (currentUserProfileKey == null || currentUserProfileKey.isEmpty()) 
        {
            currentUserProfileKey = new AuthManager().getCurrentUid();
        }
        nameTextView = findViewById(R.id.nameTextView);
        userIdTextView = findViewById(R.id.userIdTextView);
        storyTextView = findViewById(R.id.storyTextView);
        profileImageView = findViewById(R.id.profileImageView);
        Button logoutButton = findViewById(R.id.logoutButton);
        Button chatButton = findViewById(R.id.chatButton);
        showProfile();
        boolean isSelf = profileKey != null && profileKey.equals(currentUserProfileKey);
        if (isSelf) 
        {
            chatButton.setVisibility(View.GONE);
        }
        logoutButton.setOnClickListener(v -> {
            new AuthManager().signOut();
            Intent intent = new Intent(ProfileActivity.this, SplashActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
        chatButton.setOnClickListener(v -> {
            if (profileKey == null || profileKey.equals(currentUserProfileKey)) 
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
                showProfile();
            }
            @Override
            public void onError() 
            {
            }
        });
    }
    private void showProfile() 
    {
        nameTextView.setText(name != null && !name.isEmpty() ? name : "Name");
        userIdTextView.setText("User ID: " + (userId != null && !userId.isEmpty() ? userId : "-"));
        storyTextView.setText(story != null && !story.isEmpty() ? story : "Bio");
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
