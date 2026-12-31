package com.universe.app;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Map;
public class AnalyticsActivity extends BaseActivity 
{
    private TextView analyticsText;
    @Override
    protected void onCreate(Bundle savedInstanceState) 
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);
        analyticsText = findViewById(R.id.analyticsText);
        loadAnalytics();
    }
    private void loadAnalytics() 
    {
        analyticsText.setText("Loading...");
        new FirebaseManager().fetchAnalytics(new FirebaseManager.AnalyticsListener() 
        {
            @Override
            public void onResult(Map<String, String> stats) 
            {
                String[] keys = {
                    "Total users",
                    "Teachers",
                    "Students",
                    "Notices",
                    "Messages",
                    "Active users (7 days)",
                    "Groups and channels",
                    "Notice reach"
                };
                StringBuilder builder = new StringBuilder();
                for (String key : keys) 
                {
                    if (builder.length() > 0) 
                    {
                        builder.append("\n\n");
                    }
                    builder.append(key).append(": ").append(stats.get(key) == null ? "0" : stats.get(key));
                }
                analyticsText.setText(builder.toString());
            }
            @Override
            public void onError() 
            {
                analyticsText.setText("Could not load analytics.");
                Toast.makeText(AnalyticsActivity.this, "Please check your internet connection", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
