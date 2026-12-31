package com.universe.app;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
public class DevContactActivity extends BaseActivity 
{
    @Override
    protected void onCreate(Bundle savedInstanceState) 
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dev_contact);
        Button facebookButton = findViewById(R.id.facebookButton);
        Button instagramButton = findViewById(R.id.instagramButton);
        Button githubButton = findViewById(R.id.githubButton);
        facebookButton.setOnClickListener(v -> openUrl("https://www.facebook.com/share/1DgGA3puAB/"));
        instagramButton.setOnClickListener(v -> openUrl("https://www.instagram.com/manam_the_wildfire?stkn=NDB2YWpsdnQ5MmFq"));
        githubButton.setOnClickListener(v -> openUrl("https://github.com/Md-Manam-Khan"));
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