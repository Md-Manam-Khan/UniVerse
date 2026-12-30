package com.universe.app;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
public class ChangePasswordActivity extends BaseActivity 
{
    private EditText currentPasswordEditText;
    private EditText newPasswordEditText;
    private EditText confirmPasswordEditText;
    private AuthManager authManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) 
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);
        authManager = new AuthManager();
        currentPasswordEditText = findViewById(R.id.currentPasswordEditText);
        newPasswordEditText = findViewById(R.id.newPasswordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        Button saveButton = findViewById(R.id.saveButton);
        saveButton.setOnClickListener(v -> {
            String currentPassword = currentPasswordEditText.getText().toString();
            String newPassword = newPasswordEditText.getText().toString();
            String confirmPassword = confirmPasswordEditText.getText().toString();
            if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) 
            {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!newPassword.equals(confirmPassword)) 
            {
                Toast.makeText(this, "New passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }
            if (newPassword.length() < 8 || newPassword.length() > 128) 
            {
                Toast.makeText(this, "Password must be 8 to 128 characters", Toast.LENGTH_SHORT).show();
                return;
            }
            if (newPassword.equals(currentPassword)) 
            {
                Toast.makeText(this, "New password must be different from the current password", Toast.LENGTH_SHORT).show();
                return;
            }
            saveButton.setEnabled(false);
            authManager.changePassword(currentPassword, newPassword, new AuthManager.AuthListener() 
            {
                @Override
                public void onSuccess() 
                {
                    saveButton.setEnabled(true);
                    Toast.makeText(ChangePasswordActivity.this, "Password updated successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                }
                @Override
                public void onError(String message) 
                {
                    saveButton.setEnabled(true);
                    Toast.makeText(ChangePasswordActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}
