package com.universe.app;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import java.util.Collections;
import java.util.Map;
public class StudentLoginActivity extends BaseActivity
{
    private EditText studentIdEditText;
    private EditText studentPasswordEditText;
    private LocalDataManager dataManager;
    private FirebaseManager firebaseManager;
    private AuthManager authManager;
    private boolean autoLogin;
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_login);
        dataManager = new LocalDataManager(this);
        firebaseManager = new FirebaseManager();
        authManager = new AuthManager();
        studentIdEditText = findViewById(R.id.studentNameEditText);
        studentPasswordEditText = findViewById(R.id.studentPasswordEditText);
        Button enterButton = findViewById(R.id.studentEnterButton);
        Button resetPasswordButton = findViewById(R.id.resetPasswordButton);
        resetPasswordButton.setOnClickListener(v -> {
            String email = studentIdEditText.getText().toString().trim();
            authManager.sendPasswordReset(email, new AuthManager.AuthListener()
            {
                @Override
                public void onSuccess()
                {
                    Toast.makeText(StudentLoginActivity.this, "Password reset email sent", Toast.LENGTH_SHORT).show();
                }
                @Override
                public void onError(String message)
                {
                    Toast.makeText(StudentLoginActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        });
        String savedUid = authManager.getCurrentUid();
        if (savedUid != null && dataManager.isSaveLoginEnabled(savedUid)) 
        {
            autoLogin = true;
            enterButton.setEnabled(false);
            loadProfile(enterButton);
        }
        enterButton.setOnClickListener(v -> {
            String email = studentIdEditText.getText().toString().trim();
            String password = studentPasswordEditText.getText().toString();
            if (email.isEmpty() || password.isEmpty())
            {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            enterButton.setEnabled(false);
            authManager.signIn(email, password, true, new AuthManager.AuthListener()
            {
                @Override
                public void onSuccess()
                {
                    autoLogin = false;
                    loadProfile(enterButton);
                }
                @Override
                public void onError(String message)
                {
                    enterButton.setEnabled(true);
                    Toast.makeText(StudentLoginActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
    private void loadProfile(Button enterButton)
    {
        firebaseManager.fetchProfileByUid(authManager.getCurrentUid(), new FirebaseManager.ProfileListener()
        {
            @Override
            public void onResult(Map<String, String> profile)
            {
                enterButton.setEnabled(true);
                if (profile == null)
                {
                    if (!autoLogin)
                    {
                        authManager.signOut();
                        Toast.makeText(StudentLoginActivity.this, "No profile found for this account. Ask the admin.", Toast.LENGTH_SHORT).show();
                    }
                    else
                    {
                        Toast.makeText(StudentLoginActivity.this, "Please log in with a student account", Toast.LENGTH_SHORT).show();
                    }
                    return;
                }
                if (!"Student".equals(profile.get("userType")))
                {
                    if (!autoLogin)
                    {
                        authManager.signOut();
                    }
                    Toast.makeText(StudentLoginActivity.this, "This is not a student account.", Toast.LENGTH_SHORT).show();
                    return;
                }
                dataManager.importProfiles(Collections.singletonList(profile));
                Intent intent = new Intent(StudentLoginActivity.this, StudentDashboardActivity.class);
                intent.putExtra("userType", "Student");
                intent.putExtra("studentName", profile.get("name"));
                intent.putExtra("profileKey", profile.get("id"));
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
                Toast.makeText(StudentLoginActivity.this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
