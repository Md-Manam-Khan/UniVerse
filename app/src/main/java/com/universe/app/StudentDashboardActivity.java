package com.universe.app;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import java.util.Map;
public class StudentDashboardActivity extends BaseActivity
{
    private String studentName;
    private String profileKey;
    private LocalDataManager dataManager;
    private FirebaseManager.ListenerHandle notificationListener;
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);
        dataManager = new LocalDataManager(this);
        studentName = getIntent().getStringExtra("studentName");
        profileKey = getIntent().getStringExtra("profileKey");
        if (studentName == null)
        {
            studentName = "Student";
        }
        Button logoutButton = findViewById(R.id.logoutButton);
        Button profileButton = findViewById(R.id.profileButton);
        Button groupsButton = findViewById(R.id.groupsButton);
        Button teacherButton = findViewById(R.id.teacherButton);
        Button studentButton = findViewById(R.id.studentButton);
        TextView messageNotificationBox = findViewById(R.id.messageNotificationBox);
        if (android.os.Build.VERSION.SDK_INT >= 33)
        {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
        FirebaseManager firebaseManager = new FirebaseManager();
        final long[] lastNotifiedTimestamp = {dataManager.getLastNotifiedTimestamp(profileKey)};
        final boolean[] firstSnapshot = {true};
        notificationListener = firebaseManager.listenForLatestIncomingMessage(profileKey, (senderName, timestamp) -> {
            boolean isFirst = firstSnapshot[0];
            firstSnapshot[0] = false;
            if (isFirst)
            {
                if (senderName != null && timestamp > lastNotifiedTimestamp[0])
                {
                    lastNotifiedTimestamp[0] = timestamp;
                    dataManager.setLastNotifiedTimestamp(profileKey, timestamp);
                }
                if (senderName != null)
                {
                    messageNotificationBox.setVisibility(android.view.View.VISIBLE);
                    messageNotificationBox.setText(senderName + " texted you");
                }
                return;
            }
            if (senderName != null)
            {
                messageNotificationBox.setVisibility(android.view.View.VISIBLE);
                messageNotificationBox.setText(senderName + " texted you");
                if (timestamp > lastNotifiedTimestamp[0])
                {
                    lastNotifiedTimestamp[0] = timestamp;
                    dataManager.setLastNotifiedTimestamp(profileKey, timestamp);
                    NotificationHelper.showMessageNotification(this, senderName);
                }
            }
        });
        logoutButton.setOnClickListener(v -> {
            new AuthManager().signOut();
            Intent intent = new Intent(StudentDashboardActivity.this, SplashActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
        profileButton.setOnClickListener(v -> {
            Intent intent = new Intent(StudentDashboardActivity.this, ProfileEditActivity.class);
            intent.putExtra("profileKey", profileKey);
            intent.putExtra("userType", "Student");
            startActivity(intent);
        });
        groupsButton.setOnClickListener(v -> {
            Intent intent = new Intent(StudentDashboardActivity.this, GroupsActivity.class);
            intent.putExtra("userType", "Student");
            intent.putExtra("currentUserName", studentName);
            startActivity(intent);
        });
        teacherButton.setOnClickListener(v -> {
            Intent intent = new Intent(StudentDashboardActivity.this, TeacherSearchActivity.class);
            intent.putExtra("userType", "Student");
            intent.putExtra("currentUserName", studentName);
            intent.putExtra("currentUserProfileKey", profileKey);
            startActivity(intent);
        });
        studentButton.setOnClickListener(v -> {
            Intent intent = new Intent(StudentDashboardActivity.this, StudentSearchActivity.class);
            intent.putExtra("userType", "Student");
            intent.putExtra("currentUserName", studentName);
            intent.putExtra("currentUserProfileKey", profileKey);
            startActivity(intent);
        });
    }
    @Override
    protected void onResume()
    {
        super.onResume();
        Map<String, String> profile = dataManager.getProfileByKey(profileKey);
        if (profile != null)
        {
            String latestName = profile.get("name");
            if (latestName != null && !latestName.isEmpty())
            {
                studentName = latestName;
            }
        }
    }
    @Override
    protected void onDestroy()
    {
        if (notificationListener != null)
        {
            notificationListener.remove();
        }
        super.onDestroy();
    }
}