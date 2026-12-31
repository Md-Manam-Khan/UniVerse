package com.universe.app;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import java.util.Collections;
import java.util.Map;
public class TeacherLoginActivity extends BaseActivity
{
    private EditText teacherIdEditText;
    private EditText teacherPasswordEditText;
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
        teacherIdEditText = findViewById(R.id.studentNameEditText);
        teacherPasswordEditText = findViewById(R.id.studentPasswordEditText);
        Button enterButton = findViewById(R.id.studentEnterButton);
        Button resetPasswordButton = findViewById(R.id.resetPasswordButton);
        resetPasswordButton.setOnClickListener(v -> {
            String email = teacherIdEditText.getText().toString().trim();
            authManager.sendPasswordReset(email, new AuthManager.AuthListener()
            {
                @Override
                public void onSuccess()
                {
                    Toast.makeText(TeacherLoginActivity.this, "Password reset email sent", Toast.LENGTH_SHORT).show();
                }
                @Override
                public void onError(String message)
                {
                    Toast.makeText(TeacherLoginActivity.this, message, Toast.LENGTH_SHORT).show();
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
            String email = teacherIdEditText.getText().toString().trim();
            String password = teacherPasswordEditText.getText().toString();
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
                    Toast.makeText(TeacherLoginActivity.this, message, Toast.LENGTH_SHORT).show();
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
                        Toast.makeText(TeacherLoginActivity.this, "No profile found for this account. Ask the admin.", Toast.LENGTH_SHORT).show();
                    }
                    else
                    {
                        Toast.makeText(TeacherLoginActivity.this, "Please log in with a teacher account", Toast.LENGTH_SHORT).show();
                    }
                    return;
                }
                if (!"Teacher".equals(profile.get("userType")))
                {
                    if (!autoLogin)
                    {
                        authManager.signOut();
                    }
                    Toast.makeText(TeacherLoginActivity.this, "This is not a teacher account.", Toast.LENGTH_SHORT).show();
                    return;
                }
                dataManager.importProfiles(Collections.singletonList(profile));
                Intent intent = new Intent(TeacherLoginActivity.this, TeacherDashboardActivity.class);
                intent.putExtra("userType", "Teacher");
                intent.putExtra("teacherName", profile.get("name"));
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
                Toast.makeText(TeacherLoginActivity.this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
