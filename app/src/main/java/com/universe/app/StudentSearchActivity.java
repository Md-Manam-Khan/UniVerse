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
public class StudentSearchActivity extends BaseActivity
{
    private Spinner departmentSpinner;
    private Spinner semesterSpinner;
    private EditText filterEditText;
    private ListView studentListView;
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
        setContentView(R.layout.activity_student_search);
        currentUserName = getIntent().getStringExtra("currentUserName");
        currentUserProfileKey = getIntent().getStringExtra("currentUserProfileKey");
        if (currentUserName == null)
        {
            currentUserName = "Student";
        }
        dataManager = new LocalDataManager(this);
        firebaseManager = new FirebaseManager();
        allResults = new ArrayList<>();
        departmentSpinner = findViewById(R.id.departmentSpinner);
        semesterSpinner = findViewById(R.id.semesterSpinner);
        filterEditText = findViewById(R.id.filterEditText);
        studentListView = findViewById(R.id.studentListView);
        loadMoreButton = findViewById(R.id.loadMoreButton);
        Button searchButton = findViewById(R.id.searchButton);
        ArrayAdapter<String> deptAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, new String[]{"CSE", "ME", "EEE", "CE", "English", "BBA"});
        deptAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        departmentSpinner.setAdapter(deptAdapter);
        ArrayAdapter<String> semesterAdapter = new ArrayAdapter<>(this,
                R.layout.spinner_item,
                new String[]{"1", "2", "3", "4", "5", "6", "7", "8"});
        semesterAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        semesterSpinner.setAdapter(semesterAdapter);
        adapter = new ArrayAdapter<>(this, R.layout.list_item_bold, R.id.listItemText, new ArrayList<>());
        studentListView.setAdapter(adapter);
        searchButton.setOnClickListener(v -> searchStudents());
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
        studentListView.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= allResults.size()) {
                return;
            }
            Map<String, String> student = allResults.get(position);
            Intent intent = new Intent(StudentSearchActivity.this, ProfileActivity.class);
            intent.putExtra("userType", getIntent().getStringExtra("userType"));
            intent.putExtra("name", student.get("name"));
            intent.putExtra("story", student.get("story"));
            intent.putExtra("userId", student.get("userId"));
            intent.putExtra("photo", student.get("photo"));
            intent.putExtra("contact", student.get("contact"));
            intent.putExtra("roll", student.get("roll"));
            intent.putExtra("semester", student.get("semester"));
            intent.putExtra("cgpa", student.get("cgpa"));
            intent.putExtra("cgpaVisible", student.get("cgpaVisible"));
            intent.putExtra("profileKey", student.get("key"));
            intent.putExtra("currentUserName", currentUserName);
            intent.putExtra("currentUserProfileKey", currentUserProfileKey);
            startActivity(intent);
        });
    }
    private void searchStudents()
    {
        firebaseManager.fetchAllProfiles(new FirebaseManager.ProfilesListener() {
            @Override
            public void onResult(List<Map<String, String>> profiles) {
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
        String semester = semesterSpinner.getSelectedItem().toString();
        String query = filterEditText.getText().toString();
        List<Map<String, String>> baseList = dataManager.getStudentsByDeptAndSemester(department, semester);
        hasCachedProfiles = !baseList.isEmpty();
        allResults = SearchUtils.filterProfiles(baseList, query, currentUserProfileKey);
        shownCount = 0;
        adapter.clear();
        showNextPage();
        if (allResults.isEmpty())
        {
            loadMoreButton.setVisibility(android.view.View.GONE);
            Toast.makeText(this, "No students found", Toast.LENGTH_SHORT).show();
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
