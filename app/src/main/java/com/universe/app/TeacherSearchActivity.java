package com.universe.app;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
public class TeacherSearchActivity extends BaseActivity
{
    private Spinner departmentSpinner;
    private Spinner designationSpinner;
    private EditText filterEditText;
    private ListView teacherListView;
    private Button loadMoreButton;
    private LocalDataManager dataManager;
    private FirebaseManager firebaseManager;
    private List<Map<String, String>> allResults;
    private ArrayAdapter<String> adapter;
    private String currentUserName;
    private String currentUserProfileKey;
    private int shownCount;
    private boolean hasCachedProfiles;
    private static final int PAGE_SIZE = 20;
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_search);
        currentUserName = getIntent().getStringExtra("currentUserName");
        currentUserProfileKey = getIntent().getStringExtra("currentUserProfileKey");
        if (currentUserName == null)
        {
            currentUserName = "Teacher";
        }
        dataManager = new LocalDataManager(this);
        firebaseManager = new FirebaseManager();
        allResults = new ArrayList<>();
        departmentSpinner = findViewById(R.id.departmentSpinner);
        designationSpinner = findViewById(R.id.designationSpinner);
        filterEditText = findViewById(R.id.filterEditText);
        teacherListView = findViewById(R.id.teacherListView);
        loadMoreButton = findViewById(R.id.loadMoreButton);
        Button seeButton = findViewById(R.id.seeButton);
        ArrayAdapter<String> deptAdapter = new ArrayAdapter<>(this,
                R.layout.spinner_item,
                new String[]{"CSE", "ME", "EEE", "CE", "English", "BBA"});
        deptAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        departmentSpinner.setAdapter(deptAdapter);
        ArrayAdapter<String> designationAdapter = new ArrayAdapter<>(this,
                R.layout.spinner_item,
                new String[]{"Professor", "Associate Professor", "Lecturer"});
        designationAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        designationSpinner.setAdapter(designationAdapter);
        adapter = new ArrayAdapter<>(this, R.layout.list_item_bold, R.id.listItemText, new ArrayList<>());
        teacherListView.setAdapter(adapter);
        seeButton.setOnClickListener(v -> searchTeachers());
        loadMoreButton.setOnClickListener(v -> showNextPage());
        filterEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
            @Override
            public void afterTextChanged(Editable s) {
                if (hasCachedProfiles) {
                    runSearch();
                }
            }
        });
        teacherListView.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= allResults.size()) {
                return;
            }
            Map<String, String> teacher = allResults.get(position);
            Intent intent = new Intent(TeacherSearchActivity.this, ProfileActivity.class);
            intent.putExtra("userType", getIntent().getStringExtra("userType"));
            intent.putExtra("name", teacher.get("name"));
            intent.putExtra("story", teacher.get("story"));
            intent.putExtra("userId", teacher.get("userId"));
            intent.putExtra("photo", teacher.get("photo"));
            intent.putExtra("contact", teacher.get("contact"));
            intent.putExtra("roll", teacher.get("roll"));
            intent.putExtra("semester", teacher.get("semester"));
            intent.putExtra("cgpa", teacher.get("cgpa"));
            intent.putExtra("cgpaVisible", teacher.get("cgpaVisible"));
            intent.putExtra("profileKey", teacher.get("key"));
            intent.putExtra("currentUserName", currentUserName);
            intent.putExtra("currentUserProfileKey", currentUserProfileKey);
            startActivity(intent);
        });
    }
    private void searchTeachers()
    {
        firebaseManager.fetchAllProfiles(new FirebaseManager.ProfilesListener() {
            @Override
            public void onResult(List<Map<String, String>> profiles)
            {
                dataManager.replaceProfiles(profiles);
                runSearch();
            }
            @Override
            public void onError()
            {
                runSearch();
            }
        });
    }
    private void runSearch()
    {
        String department = departmentSpinner.getSelectedItem().toString();
        String designation = designationSpinner.getSelectedItem().toString();
        String query = filterEditText.getText().toString();
        List<Map<String, String>> baseList = dataManager.getTeachersByDeptAndDesignation(department, designation);
        hasCachedProfiles = !baseList.isEmpty();
        allResults = SearchUtils.filterProfiles(baseList, query, currentUserProfileKey);
        shownCount = 0;
        adapter.clear();
        showNextPage();
        if (allResults.isEmpty())
        {
            loadMoreButton.setVisibility(android.view.View.GONE);
            Toast.makeText(this, "No teachers found", Toast.LENGTH_SHORT).show();
        }
    }
    private void showNextPage()
    {
        if (allResults.isEmpty()) {
            loadMoreButton.setVisibility(android.view.View.GONE);
            return;
        }
        int end = SearchUtils.nextPageEnd(shownCount, allResults.size(), PAGE_SIZE);
        for (int i = shownCount; i < end; i++) {
            adapter.add(SearchUtils.displayLabel(allResults.get(i)));
        }
        shownCount = end;
        adapter.notifyDataSetChanged();
        loadMoreButton.setVisibility(SearchUtils.hasMore(shownCount, allResults.size()) ? android.view.View.VISIBLE : android.view.View.GONE);
    }
}
