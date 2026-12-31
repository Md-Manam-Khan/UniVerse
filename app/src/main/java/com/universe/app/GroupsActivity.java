package com.universe.app;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class GroupsActivity extends BaseActivity 
{
    private FirebaseManager firebaseManager;
    private ArrayAdapter<String> adapter;
    private final List<Map<String, String>> allGroups = new ArrayList<>();
    private String currentUserName;
    private String userType;
    private FirebaseManager.ListenerHandle groupsListener;
    @Override
    protected void onCreate(Bundle savedInstanceState) 
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_groups);
        currentUserName = getIntent().getStringExtra("currentUserName");
        userType = getIntent().getStringExtra("userType");
        if (currentUserName == null) 
        {
            currentUserName = "User";
        }
        firebaseManager = new FirebaseManager();
        ListView groupListView = findViewById(R.id.groupListView);
        Button createGroupButton = findViewById(R.id.createGroupButton);
        adapter = new ArrayAdapter<>(this, R.layout.list_item_bold, R.id.listItemText, new ArrayList<>());
        groupListView.setAdapter(adapter);
        List<String> channelNames = new ArrayList<>();
        addDefaultChannels(allGroups, channelNames);
        adapter.clear();
        adapter.addAll(channelNames);
        adapter.notifyDataSetChanged();
        loadCustomGroups();
        groupListView.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= allGroups.size()) 
            {
                return;
            }
            Map<String, String> group = allGroups.get(position);
            Intent intent = new Intent(GroupsActivity.this, ChatActivity.class);
            intent.putExtra("userType", userType);
            intent.putExtra("groupId", group.get("id"));
            intent.putExtra("profileName", group.get("name"));
            intent.putExtra("currentUserName", currentUserName);
            startActivity(intent);
        });
        createGroupButton.setOnClickListener(v -> showCreateGroupDialog());
    }
    private void addDefaultChannels(List<Map<String, String>> groups, List<String> names) 
    {
        String[] departments = {"CSE", "ME", "EEE", "CE", "English", "BBA"};
        for (String department : departments) 
        {
            Map<String, String> group = new HashMap<>();
            group.put("id", "dept_" + department);
            group.put("name", department + " Channel");
            groups.add(group);
            names.add(group.get("name"));
        }
    }
    @Override
    protected void onDestroy() 
    {
        if (groupsListener != null) 
        {
            groupsListener.remove();
        }
        super.onDestroy();
    }
    private void loadCustomGroups() 
    {
        groupsListener = firebaseManager.listenForGroups(new FirebaseManager.GroupsListener() 
        {
            @Override
            public void onResult(List<Map<String, String>> groups) 
            {
                allGroups.clear();
                List<String> names = new ArrayList<>();
                addDefaultChannels(allGroups, names);
                for (Map<String, String> group : groups) 
                {
                    allGroups.add(group);
                    names.add(group.get("name"));
                }
                adapter.clear();
                adapter.addAll(names);
                adapter.notifyDataSetChanged();
            }
            @Override
            public void onError() 
            {
            }
        });
    }
    private void showCreateGroupDialog() 
    {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setHint("Group name");
        new AlertDialog.Builder(this)
            .setTitle("Create Group")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Create", (dialog, which) -> {
                String name = input.getText().toString().trim();
                if (name.isEmpty() || name.length() > 40) 
                {
                    Toast.makeText(this, "Group name must be 1 to 40 characters", Toast.LENGTH_SHORT).show();
                    return;
                }
                firebaseManager.createGroup(name, new AuthManager().getCurrentUid(), new FirebaseManager.ActionListener() 
                {
                    @Override
                    public void onSuccess() 
                    {
                        Toast.makeText(GroupsActivity.this, "Group created", Toast.LENGTH_SHORT).show();
                    }
                    @Override
                    public void onError() 
                    {
                        Toast.makeText(GroupsActivity.this, "Could not create group", Toast.LENGTH_SHORT).show();
                    }
                });
            })
            .show();
    }
}
