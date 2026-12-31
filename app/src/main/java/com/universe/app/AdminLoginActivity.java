package com.universe.app;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
public class AdminLoginActivity extends BaseActivity
{
    private EditText adminEmailEditText;
    private EditText adminPasswordEditText;
    private FirebaseManager firebaseManager;
    private AuthManager authManager;
    private LocalDataManager dataManager;
    private boolean autoLogin;
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);
        firebaseManager = new FirebaseManager();
        authManager = new AuthManager();
        dataManager = new LocalDataManager(this);
        adminEmailEditText = findViewById(R.id.adminNameEditText);
        adminPasswordEditText = findViewById(R.id.adminPasswordEditText);
        Button enterButton = findViewById(R.id.adminEnterButton);
        Button resetPasswordButton = findViewById(R.id.resetPasswordButton);
        resetPasswordButton.setOnClickListener(v -> {
            String email = adminEmailEditText.getText().toString().trim();
            authManager.sendPasswordReset(email, new AuthManager.AuthListener()
            {
                @Override
                public void onSuccess()
                {
                    Toast.makeText(AdminLoginActivity.this, "Password reset email sent", Toast.LENGTH_SHORT).show();
                }
                @Override
                public void onError(String message)
                {
                    Toast.makeText(AdminLoginActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        });
        String savedUid = authManager.getCurrentUid();
        if (savedUid != null && dataManager.isSaveLoginEnabled(savedUid)) 
        {
            autoLogin = true;
            enterButton.setEnabled(false);
            checkAdmin(enterButton);
        }
        enterButton.setOnClickListener(v -> {
            String email = adminEmailEditText.getText().toString().trim();
            String password = adminPasswordEditText.getText().toString();
            if (email.isEmpty() || password.isEmpty())
            {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            enterButton.setEnabled(false);
            authManager.signIn(email, password, false, new AuthManager.AuthListener()
            {
                @Override
                public void onSuccess()
                {
                    autoLogin = false;
                    checkAdmin(enterButton);
                }
                @Override
                public void onError(String message)
                {
                    enterButton.setEnabled(true);
                    Toast.makeText(AdminLoginActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
    private void checkAdmin(Button enterButton)
    {
        firebaseManager.checkIsAdmin(authManager.getCurrentUid(), new FirebaseManager.AdminCheckListener()
        {
            @Override
            public void onResult(boolean isAdmin)
            {
                enterButton.setEnabled(true);
                if (!isAdmin)
                {
                    if (!autoLogin)
                    {
                        authManager.signOut();
                    }
                    Toast.makeText(AdminLoginActivity.this, "This is not an admin account.", Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent intent = new Intent(AdminLoginActivity.this, AdminDashboardActivity.class);
                intent.putExtra("userType", "Admin");
                startActivity(intent);
                finish();
            }
            @Override
            public void onError()
            {
                enterButton.setEnabled(true);
                if (!autoLogin)
                {
                    authManager.signOut();
                }
                Toast.makeText(AdminLoginActivity.this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
