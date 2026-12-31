package com.universe.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class MainMenuActivity extends BaseActivity {

    private TextView noticeBox;
    private FirebaseManager firebaseManager;
    private FirebaseManager.ListenerHandle noticeListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_menu);

        firebaseManager = new FirebaseManager();
        noticeBox = findViewById(R.id.noticeBox);

        loadNotices();

        Button adminLoginButton = findViewById(R.id.adminLoginButton);
        Button playGamesButton = findViewById(R.id.playGamesButton);
        Button studentLoginButton = findViewById(R.id.studentLoginButton);
        Button teacherLoginButton = findViewById(R.id.teacherLoginButton);

        playGamesButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainMenuActivity.this, GamesActivity.class);
            startActivity(intent);
        });

        adminLoginButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainMenuActivity.this, AdminLoginActivity.class);
            startActivity(intent);
        });

        studentLoginButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainMenuActivity.this, StudentLoginActivity.class);
            startActivity(intent);
        });

        teacherLoginButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainMenuActivity.this, TeacherLoginActivity.class);
            startActivity(intent);
        });
    }

    private void loadNotices() {
        noticeListener = firebaseManager.listenForLatestNotice(notice -> noticeBox.setText(notice));
    }

    @Override
    protected void onDestroy() {
        if (noticeListener != null) {
            noticeListener.remove();
        }
        super.onDestroy();
    }
}
