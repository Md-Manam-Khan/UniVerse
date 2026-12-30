package com.universe.app;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
public class ChangeNameActivity extends BaseActivity 
{
    private EditText newNameEditText;
    private EditText currentPasswordEditText;
    private LocalDataManager dataManager;
    private FirebaseManager firebaseManager;
    private AuthManager authManager;
    private String profileKey;
    @Override
    protected void onCreate(Bundle savedInstanceState) 
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_name);
        dataManager = new LocalDataManager(this);
        firebaseManager = new FirebaseManager();
        authManager = new AuthManager();
        profileKey = getIntent().getStringExtra("profileKey");
        newNameEditText = findViewById(R.id.newNameEditText);
        currentPasswordEditText = findViewById(R.id.currentPasswordEditText);
        Button saveButton = findViewById(R.id.saveButton);
        saveButton.setOnClickListener(v -> {
            String newName = newNameEditText.getText().toString().trim();
            String currentPassword = currentPasswordEditText.getText().toString();
            if (newName.isEmpty() || currentPassword.isEmpty()) 
            {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            if (newName.length() > FirebaseManager.MAX_NAME_LENGTH) 
            {
                Toast.makeText(this, "Name is too long", Toast.LENGTH_SHORT).show();
                return;
            }
            if (profileKey == null || profileKey.isEmpty() || !profileKey.equals(authManager.getCurrentUid())) 
            {
                Toast.makeText(this, "Profile not found", Toast.LENGTH_SHORT).show();
                return;
            }
            saveButton.setEnabled(false);
            authManager.reauthenticate(currentPassword, new AuthManager.AuthListener() 
            {
                @Override
                public void onSuccess() 
                {
                    saveName(saveButton, newName);
                }
                @Override
                public void onError(String message) 
                {
                    saveButton.setEnabled(true);
                    Toast.makeText(ChangeNameActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
    private void saveName(Button saveButton, String newName) 
    {
        firebaseManager.updateName(profileKey, newName, new FirebaseManager.ActionListener() 
        {
            @Override
            public void onSuccess() 
            {
                saveButton.setEnabled(true);
                dataManager.updateProfileName(profileKey, newName);
                Toast.makeText(ChangeNameActivity.this, "Name updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            }
            @Override
            public void onError() 
            {
                saveButton.setEnabled(true);
                Toast.makeText(ChangeNameActivity.this, "Could not update name. Check your connection and try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
