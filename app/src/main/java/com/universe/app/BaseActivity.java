package com.universe.app;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Switch;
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
        setupDarkModeSwitch();
    }
    private void setupDarkModeSwitch() 
    {
        View toggle = findViewById(R.id.darkModeSwitch);
        if (toggle instanceof Switch) 
        {
            Switch darkModeSwitch = (Switch) toggle;
            darkModeSwitch.setChecked(darkModeManager.isDarkMode());
            darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> darkModeManager.setDarkMode(isChecked));
        }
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
            int barsType = WindowInsetsCompat.Type.systemBars();
            int imeType = WindowInsetsCompat.Type.ime();
            int barsLeft = insets.getInsets(barsType).left;
            int barsTop = insets.getInsets(barsType).top;
            int barsRight = insets.getInsets(barsType).right;
            int barsBottom = insets.getInsets(barsType).bottom;
            int imeBottom = insets.getInsets(imeType).bottom;
            int bottom = Math.max(barsBottom, imeBottom);
            int extraTop = Math.round(12 * v.getResources().getDisplayMetrics().density);
            v.setPadding(initialPaddingLeft + barsLeft, initialPaddingTop + barsTop + extraTop, initialPaddingRight + barsRight, initialPaddingBottom + bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(root);
    }
}
