package com.universe.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LocalDataManager {
    private static final String PREFS_NAME = "BAUSTAppData";
    private static final String KEY_NOTICES = "notices";
    private static final String KEY_PROFILES = "profiles";

    private SharedPreferences prefs;

    public LocalDataManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().remove("students").remove("admin_name").remove("admin_password").apply();
    }

    public void saveNotice(String message, String date, long timestamp) {
        try {
            JSONArray notices = getNoticesArray();
            JSONObject notice = new JSONObject();
            long id = System.currentTimeMillis();
            notice.put("message", message);
            notice.put("date", date);
            notice.put("timestamp", timestamp);
            notice.put("id", id);
            notices.put(notice);
            prefs.edit().putString(KEY_NOTICES, notices.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private JSONArray getNoticesArray() {
        String noticesJson = prefs.getString(KEY_NOTICES, "[]");
        try {
            return new JSONArray(noticesJson);
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    public void updateProfileName(String profileKey, String name) {
        try {
            JSONArray profiles = getProfilesArray();
            JSONArray updatedProfiles = new JSONArray();
            for (int i = 0; i < profiles.length(); i++) {
                JSONObject profile = profiles.getJSONObject(i);
                if (profile.optString("id", "").equals(profileKey)) {
                    profile.put("name", name);
                }
                updatedProfiles.put(profile);
            }
            prefs.edit().putString(KEY_PROFILES, updatedProfiles.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public void updateProfile(String profileKey, String name, String story) {
        try {
            JSONArray profiles = getProfilesArray();
            JSONArray updatedProfiles = new JSONArray();
            for (int i = 0; i < profiles.length(); i++) {
                JSONObject profile = profiles.getJSONObject(i);
                if (profile.optString("id", "").equals(profileKey)) {
                    profile.put("name", name);
                    profile.put("story", story);
                }
                updatedProfiles.put(profile);
            }
            prefs.edit().putString(KEY_PROFILES, updatedProfiles.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public Map<String, String> getProfileByKey(String profileKey) {
        try {
            JSONArray profiles = getProfilesArray();
            for (int i = 0; i < profiles.length(); i++) {
                JSONObject profile = profiles.getJSONObject(i);
                if (profile.optString("id", "").equals(profileKey)) {
                    Map<String, String> result = new HashMap<>();
                    result.put("name", profile.optString("name", ""));
                    result.put("story", profile.optString("story", ""));
                    result.put("userType", profile.optString("userType", ""));
                    result.put("userId", profile.optString("userId", ""));
                    result.put("email", profile.optString("email", ""));
                    return result;
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Map<String, String>> getTeachersByDeptAndDesignation(String department, String designation) {
        List<Map<String, String>> result = new ArrayList<>();
        try {
            JSONArray profiles = getProfilesArray();
            for (int i = 0; i < profiles.length(); i++) {
                JSONObject profile = profiles.getJSONObject(i);
                if (profile.optString("userType", "").equals("Teacher") &&
                    profile.optString("department", "").equals(department) &&
                    profile.optString("designation", "").equals(designation)) {
                    Map<String, String> teacher = new HashMap<>();
                    teacher.put("name", profile.optString("name", ""));
                    teacher.put("story", profile.optString("story", ""));
                    teacher.put("userId", profile.optString("userId", ""));
                    teacher.put("key", profile.optString("id", ""));
                    result.add(teacher);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return result;
    }

    public List<Map<String, String>> getStudentsByDeptAndSemester(String department, String semester) {
        List<Map<String, String>> result = new ArrayList<>();
        try {
            JSONArray profiles = getProfilesArray();
            for (int i = 0; i < profiles.length(); i++) {
                JSONObject profile = profiles.getJSONObject(i);
                if (profile.optString("userType", "").equals("Student") &&
                    profile.optString("department", "").equals(department) &&
                    profile.optString("semester", "").equals(semester)) {
                    Map<String, String> student = new HashMap<>();
                    student.put("name", profile.optString("name", ""));
                    student.put("story", profile.optString("story", ""));
                    student.put("userId", profile.optString("userId", ""));
                    student.put("key", profile.optString("id", ""));
                    result.add(student);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return result;
    }

    public void importProfiles(List<Map<String, String>> profiles) {
        try {
            JSONArray arr = new JSONArray();
            for (Map<String, String> p : profiles) {
                JSONObject o = new JSONObject();
                o.put("name", p.get("name"));
                o.put("story", p.get("story"));
                o.put("department", p.get("department"));
                o.put("userType", p.get("userType"));
                o.put("designation", p.get("designation"));
                o.put("semester", p.get("semester"));
                o.put("userId", p.get("userId") == null ? "" : p.get("userId"));
                o.put("email", p.get("email") == null ? "" : p.get("email"));
                o.put("id", p.get("id"));
                arr.put(o);
            }
            prefs.edit().putString(KEY_PROFILES, arr.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private JSONArray getProfilesArray() {
        String profilesJson = prefs.getString(KEY_PROFILES, "[]");
        try {
            return new JSONArray(profilesJson);
        } catch (JSONException e) {
            return new JSONArray();
        }
    }
}
