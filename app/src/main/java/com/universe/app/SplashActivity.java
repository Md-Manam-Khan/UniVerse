package com.universe.app;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
public class SplashActivity extends BaseActivity
{
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        AuthManager authManager = new AuthManager();
        String currentUid = authManager.getCurrentUid();
        if (currentUid != null && !new LocalDataManager(this).isSaveLoginEnabled(currentUid))
        {
            authManager.signOut();
        }
        ImageView universityLogo = findViewById(R.id.universityLogo);
        universityLogo.setOnClickListener(v -> {
            String url = "https://baustkhulna.ac.bd/";
            try 
            {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            }
            catch (ActivityNotFoundException e) 
            {
                Toast.makeText(SplashActivity.this, "No browser found", Toast.LENGTH_SHORT).show();
            }
        });
        Button enterButton = findViewById(R.id.enterButton);
        enterButton.setOnClickListener(v -> {
            Intent intent = new Intent(SplashActivity.this, MainMenuActivity.class);
            startActivity(intent);
        });

        Button devContactButton = findViewById(R.id.devContactButton);
        if (devContactButton != null) {
            devContactButton.setOnClickListener(v -> {
                Intent intent = new Intent(SplashActivity.this, DevContactActivity.class);
                startActivity(intent);
            });
        }
    }
}