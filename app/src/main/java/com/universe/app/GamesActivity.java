package com.universe.app;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
public class GamesActivity extends BaseActivity 
{
    @Override
    protected void onCreate(Bundle savedInstanceState) 
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_games);
        Button manamTosserButton = findViewById(R.id.manamTosserButton);
        Button orbitHopperButton = findViewById(R.id.orbitHopperButton);
        manamTosserButton.setOnClickListener(v -> openUrl("https://md-manam-khan.github.io/AI-Assisted-Projects/Manam-Tosser/"));
        orbitHopperButton.setOnClickListener(v -> openUrl("https://md-manam-khan.github.io/AI-Assisted-Projects/Orbit-Hopper/"));
    }
    private void openUrl(String url) 
    {
        try 
        {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        }
        catch (ActivityNotFoundException e) 
        {
            Toast.makeText(this, "No browser found", Toast.LENGTH_SHORT).show();
        }
    }
}
