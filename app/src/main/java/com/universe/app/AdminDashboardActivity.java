package com.universe.app;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
public class AdminDashboardActivity extends BaseActivity
{
    private EditText messageEditText;
    private LinearLayout addInfoLayout;
    private Spinner userTypeSpinner;
    private Spinner departmentSpinner;
    private Spinner designationOrSemesterSpinner;
    private android.widget.TextView designationOrSemesterLabel;
    private EditText nameEditText;
    private EditText emailEditText;
    private EditText userIdEditText;
    private EditText contactEditText;
    private EditText rollEditText;
    private EditText initialPasswordEditText;
    private LocalDataManager dataManager;
    private FirebaseManager firebaseManager;
    private AuthManager authManager;
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        dataManager = new LocalDataManager(this);
        firebaseManager = new FirebaseManager();
        authManager = new AuthManager();
        firebaseManager.checkIsAdmin(authManager.getCurrentUid(), new FirebaseManager.AdminCheckListener()
        {
            @Override
            public void onResult(boolean isAdmin)
            {
                if (!isAdmin)
                {
                    authManager.signOut();
                    Toast.makeText(AdminDashboardActivity.this, "This is not an admin account.", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
            @Override
            public void onError()
            {
                Toast.makeText(AdminDashboardActivity.this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
        messageEditText = findViewById(R.id.messageEditText);
        addInfoLayout = findViewById(R.id.addInfoLayout);
        userTypeSpinner = findViewById(R.id.userTypeSpinner);
        departmentSpinner = findViewById(R.id.departmentSpinner);
        designationOrSemesterSpinner = findViewById(R.id.designationOrSemesterSpinner);
        designationOrSemesterLabel = findViewById(R.id.designationOrSemesterLabel);
        nameEditText = findViewById(R.id.nameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        userIdEditText = findViewById(R.id.userIdEditText);
        contactEditText = findViewById(R.id.contactEditText);
        rollEditText = findViewById(R.id.rollEditText);
        initialPasswordEditText = findViewById(R.id.initialPasswordEditText);
        Button logoutButton = findViewById(R.id.logoutButton);
        Button sendButton = findViewById(R.id.sendButton);
        Button analyticsButton = findViewById(R.id.analyticsButton);
        Button myProfileButton = findViewById(R.id.myProfileButton);
        Switch saveLoginSwitch = findViewById(R.id.saveLoginSwitch);
        String sessionUid = authManager.getCurrentUid();
        if (sessionUid != null) 
        {
            saveLoginSwitch.setChecked(dataManager.isSaveLoginEnabled(sessionUid));
            saveLoginSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> dataManager.setSaveLoginEnabled(sessionUid, isChecked));
        }
        Button addInfoButton = findViewById(R.id.addInfoButton);
        Button enterInfoButton = findViewById(R.id.enterInfoButton);
        analyticsButton.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, AnalyticsActivity.class);
            startActivity(intent);
        });
        myProfileButton.setOnClickListener(v -> {
            String adminUid = authManager.getCurrentUid();
            firebaseManager.fetchProfileByUid(adminUid, new FirebaseManager.ProfileListener() {
                @Override
                public void onResult(Map<String, String> profile) {
                    if (profile == null) {
                        Toast.makeText(AdminDashboardActivity.this, "No profile found for this admin account.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Intent intent = new Intent(AdminDashboardActivity.this, ProfileEditActivity.class);
                    intent.putExtra("profileKey", adminUid);
                    intent.putExtra("userType", "Admin");
                    startActivity(intent);
                }
                @Override
                public void onError() {
                    Toast.makeText(AdminDashboardActivity.this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
                }
            });
        });
        ArrayAdapter<String> userTypeAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, new String[]{"Teacher", "Student"});
        userTypeAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        userTypeSpinner.setAdapter(userTypeAdapter);
        ArrayAdapter<String> deptAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, new String[]{"CSE", "ME", "EEE", "CE", "English", "BBA"});
        deptAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        departmentSpinner.setAdapter(deptAdapter);
        userTypeSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (position == 0)
                {
                    designationOrSemesterLabel.setText("Designation");
                    designationOrSemesterSpinner.setPrompt("Designation");
                    ArrayAdapter<String> designationAdapter = new ArrayAdapter<>(AdminDashboardActivity.this, R.layout.spinner_item, new String[]{"Professor", "Associate Professor", "Lecturer"});
                    designationAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
                    designationOrSemesterSpinner.setAdapter(designationAdapter);
                }
                else
                {
                    designationOrSemesterLabel.setText("Semester");
                    designationOrSemesterSpinner.setPrompt("Semester");
                    ArrayAdapter<String> semesterAdapter = new ArrayAdapter<>(AdminDashboardActivity.this, R.layout.spinner_item, new String[]{"1", "2", "3", "4", "5", "6", "7", "8"});
                    semesterAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
                    designationOrSemesterSpinner.setAdapter(semesterAdapter);
                }
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
        logoutButton.setOnClickListener(v -> {
            authManager.signOut();
            Intent intent = new Intent(AdminDashboardActivity.this, SplashActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
        sendButton.setOnClickListener(v -> {
            String message = messageEditText.getText().toString().trim();
            if (message.isEmpty())
            {
                Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show();
                return;
            }
            if (message.length() > FirebaseManager.MAX_NOTICE_LENGTH)
            {
                Toast.makeText(this, "Notice is too long", Toast.LENGTH_SHORT).show();
                return;
            }
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            final String date = dateFormat.format(new Date());
            final long timestamp = System.currentTimeMillis();
            sendButton.setEnabled(false);
            firebaseManager.postNotice(message, date, timestamp, new FirebaseManager.ActionListener()
            {
                @Override
                public void onSuccess()
                {
                    sendButton.setEnabled(true);
                    dataManager.saveNotice(message, date, timestamp);
                    messageEditText.setText("");
                    Toast.makeText(AdminDashboardActivity.this, "Notice sent successfully!", Toast.LENGTH_SHORT).show();
                }
                @Override
                public void onError()
                {
                    sendButton.setEnabled(true);
                    Toast.makeText(AdminDashboardActivity.this, "Could not send notice. Check your connection and try again.", Toast.LENGTH_SHORT).show();
                }
            });
        });
        addInfoButton.setOnClickListener(v -> {
            if (addInfoLayout.getVisibility() == View.GONE) {
                addInfoLayout.setVisibility(View.VISIBLE);
            } else {
                addInfoLayout.setVisibility(View.GONE);
            }
        });
        enterInfoButton.setOnClickListener(v -> {
            String userType = userTypeSpinner.getSelectedItem().toString();
            String department = departmentSpinner.getSelectedItem().toString();
            String designationOrSemester = designationOrSemesterSpinner.getSelectedItem().toString();
            String name = nameEditText.getText().toString().trim();
            String email = emailEditText.getText().toString().trim();
            String userId = userIdEditText.getText().toString().trim();
            String contact = contactEditText.getText().toString().trim();
            String roll = rollEditText.getText().toString().trim();
            String initialPassword = initialPasswordEditText.getText().toString();
            if (name.isEmpty() || email.isEmpty() || userId.isEmpty() || contact.isEmpty() || initialPassword.isEmpty())
            {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches())
            {
                Toast.makeText(this, "Not valid email", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!UserIdValidator.isValid(userId))
                {
                    Toast.makeText(this, "User ID must be 3 to 30 letters, numbers, spaces, underscores or dots", Toast.LENGTH_SHORT).show();
                    return;
                }
            if (!StudentInfo.isValidContact(contact))
            {
                Toast.makeText(this, "Contact number must be 7 to 20 digits", Toast.LENGTH_SHORT).show();
                return;
            }
            if (userType.equals("Student") && roll.isEmpty())
            {
                Toast.makeText(this, "Please enter the UID (roll number)", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!roll.isEmpty() && !StudentInfo.isValidRoll(roll))
            {
                Toast.makeText(this, "UID must be 3 to 30 letters or numbers", Toast.LENGTH_SHORT).show();
                return;
            }
            if (initialPassword.length() < 8 || initialPassword.length() > 128)
            {
                Toast.makeText(this, "Password must be 8 to 128 characters", Toast.LENGTH_SHORT).show();
                return;
            }
            if (name.length() > FirebaseManager.MAX_NAME_LENGTH)
            {
                Toast.makeText(this, "Name is too long", Toast.LENGTH_SHORT).show();
                return;
            }
            String designation = userType.equals("Teacher") ? designationOrSemester : "";
            String semester = userType.equals("Student") ? designationOrSemester : "";
            enterInfoButton.setEnabled(false);
            authManager.createAccount(this, email, initialPassword, new AuthManager.AccountListener()
            {
                @Override
                public void onSuccess(String newUid)
                {
                    firebaseManager.saveProfile(newUid, name, "", department, userType, designation, semester, userId, contact, roll, email, new FirebaseManager.ActionListener()
                    {
                        @Override
                        public void onSuccess()
                        {
                            enterInfoButton.setEnabled(true);
                            nameEditText.setText("");
                            emailEditText.setText("");
                            userIdEditText.setText("");
                            contactEditText.setText("");
                            rollEditText.setText("");
                            initialPasswordEditText.setText("");
                            Toast.makeText(AdminDashboardActivity.this, "Account created! Verification email sent.", Toast.LENGTH_SHORT).show();
                        }
                        @Override
                        public void onError()
                        {
                            authManager.deleteCreatedAccount(AdminDashboardActivity.this, email, initialPassword, new AuthManager.AuthListener()
                            {
                                @Override
                                public void onSuccess()
                                {
                                }
                                @Override
                                public void onError(String message)
                                {
                                }
                            });
                            enterInfoButton.setEnabled(true);
                            Toast.makeText(AdminDashboardActivity.this, "Could not save profile. Account was not created.", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
                @Override
                public void onError(String message)
                {
                    enterInfoButton.setEnabled(true);
                    Toast.makeText(AdminDashboardActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}
