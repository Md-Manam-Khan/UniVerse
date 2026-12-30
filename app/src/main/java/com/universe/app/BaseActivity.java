package com.universe.app;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
public abstract class BaseActivity extends AppCompatActivity 
{
    protected DarkModeManager darkModeManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) 
    {
        applyRoleTheme();
        darkModeManager = new DarkModeManager(this);
        darkModeManager.applySavedMode();
        super.onCreate(savedInstanceState);
    }
    private void applyRoleTheme() 
    {
        String role = getIntent().getStringExtra("userType");
        if ("Admin".equals(role)) 
        {
            setTheme(R.style.Theme_UniVerse_Admin);
        }
        else if ("Teacher".equals(role)) 
        {
            setTheme(R.style.Theme_UniVerse_Teacher);
        }
        else if ("Student".equals(role)) 
        {
            setTheme(R.style.Theme_UniVerse_Student);
        }
    }
    @Override
    public void onPostCreate(Bundle savedInstanceState) 
    {
        super.onPostCreate(savedInstanceState);
        applyKeyboardResize();
    }
    private void applyKeyboardResize() 
    {
        ViewGroup content = findViewById(android.R.id.content);
        if (content == null || content.getChildCount() == 0) 
        {
            return;
        }
        View root = content.getChildAt(0);
        int initialPaddingBottom = root.getPaddingBottom();
        int initialPaddingLeft = root.getPaddingLeft();
        int initialPaddingTop = root.getPaddingTop();
        int initialPaddingRight = root.getPaddingRight();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            int imeHeight = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
            int navHeight = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
            int extraBottom = Math.max(imeHeight - navHeight, 0);
            v.setPadding(initialPaddingLeft, initialPaddingTop, initialPaddingRight, initialPaddingBottom + extraBottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }
}