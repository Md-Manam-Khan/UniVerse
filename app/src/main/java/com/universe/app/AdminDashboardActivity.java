package com.universe.app;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
public class AdminDashboardActivity extends BaseActivity
{
    private EditText messageEditText;
    private LinearLayout addInfoLayout;
    private Spinner userTypeSpinner;
    private Spinner departmentSpinner;
    private Spinner designationOrSemesterSpinner;
    private EditText uidEditText;
    private EditText nameEditText;
    private EditText storyEditText;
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
        uidEditText = findViewById(R.id.uidEditText);
        nameEditText = findViewById(R.id.nameEditText);
        storyEditText = findViewById(R.id.storyEditText);
        Button logoutButton = findViewById(R.id.logoutButton);
        Button sendButton = findViewById(R.id.sendButton);
        Button addInfoButton = findViewById(R.id.addInfoButton);
        Button enterInfoButton = findViewById(R.id.enterInfoButton);
        ArrayAdapter<String> userTypeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new String[]{"Teacher", "Student"});
        userTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        userTypeSpinner.setAdapter(userTypeAdapter);
        ArrayAdapter<String> deptAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new String[]{"CSE", "ME", "EEE", "CE", "English", "BBA"});
        deptAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        departmentSpinner.setAdapter(deptAdapter);
        userTypeSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (position == 0)
                {
                    ArrayAdapter<String> designationAdapter = new ArrayAdapter<>(AdminDashboardActivity.this, android.R.layout.simple_spinner_item, new String[]{"Professor", "Associate Professor", "Lecturer"});
                    designationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    designationOrSemesterSpinner.setAdapter(designationAdapter);
                }
                else
                {
                    ArrayAdapter<String> semesterAdapter = new ArrayAdapter<>(AdminDashboardActivity.this, android.R.layout.simple_spinner_item, new String[]{"1", "2", "3", "4", "5", "6", "7", "8"});
                    semesterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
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
            String uid = uidEditText.getText().toString().trim();
            String name = nameEditText.getText().toString().trim();
            String story = storyEditText.getText().toString().trim();
            if (!uid.isEmpty() && !name.isEmpty() && !story.isEmpty())
            {
                if (!uid.matches("[A-Za-z0-9]+"))
                {
                    Toast.makeText(this, "User ID must be letters and numbers only", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (name.length() > FirebaseManager.MAX_NAME_LENGTH || story.length() > FirebaseManager.MAX_STORY_LENGTH)
                {
                    Toast.makeText(this, "Name or bio is too long", Toast.LENGTH_SHORT).show();
                    return;
                }
                String designation = userType.equals("Teacher") ? designationOrSemester : "";
                String semester = userType.equals("Student") ? designationOrSemester : "";
                enterInfoButton.setEnabled(false);
                firebaseManager.saveProfile(uid, name, story, department, userType, designation, semester, new FirebaseManager.ActionListener()
                {
                    @Override
                    public void onSuccess()
                    {
                        enterInfoButton.setEnabled(true);
                        uidEditText.setText("");
                        nameEditText.setText("");
                        storyEditText.setText("");
                        Toast.makeText(AdminDashboardActivity.this, "Profile added!", Toast.LENGTH_SHORT).show();
                    }
                    @Override
                    public void onError()
                    {
                        enterInfoButton.setEnabled(true);
                        Toast.makeText(AdminDashboardActivity.this, "Could not add profile. Check the user ID and your connection.", Toast.LENGTH_SHORT).show();
                    }
                });
            }
            else
            {
                Toast.makeText(this, "Please fill user ID, name and bio", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
