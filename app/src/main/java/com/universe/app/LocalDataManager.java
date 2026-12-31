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
    private static final String KEY_MESSAGES_PREFIX = "messages_";
    private static final String KEY_SAVE_LOGIN_PREFIX = "save_login_";
    private static final String KEY_NOTIFIED_PREFIX = "last_notified_";

    private SharedPreferences prefs;

    public LocalDataManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().remove("students").remove("admin_name").remove("admin_password").apply();
    }

    public boolean isSaveLoginEnabled(String profileKey) {
        if (profileKey == null || profileKey.isEmpty()) {
            return true;
        }
        return prefs.getBoolean(KEY_SAVE_LOGIN_PREFIX + profileKey, true);
    }

    public void setSaveLoginEnabled(String profileKey, boolean enabled) {
        if (profileKey == null || profileKey.isEmpty()) {
            return;
        }
        prefs.edit().putBoolean(KEY_SAVE_LOGIN_PREFIX + profileKey, enabled).apply();
    }

    public long getLastNotifiedTimestamp(String profileKey) {
        if (profileKey == null || profileKey.isEmpty()) {
            return 0;
        }
        return prefs.getLong(KEY_NOTIFIED_PREFIX + profileKey, 0);
    }

    public void setLastNotifiedTimestamp(String profileKey, long timestamp) {
        if (profileKey == null || profileKey.isEmpty()) {
            return;
        }
        prefs.edit().putLong(KEY_NOTIFIED_PREFIX + profileKey, timestamp).apply();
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

    public void updateProfile(String profileKey, String name, String story, String userId, String photo, String cgpa, boolean cgpaVisible) {
        try {
            JSONArray profiles = getProfilesArray();
            JSONArray updatedProfiles = new JSONArray();
            for (int i = 0; i < profiles.length(); i++) {
                JSONObject profile = profiles.getJSONObject(i);
                if (profile.optString("id", "").equals(profileKey)) {
                    profile.put("name", name);
                    profile.put("story", story);
                    profile.put("userId", userId == null ? "" : userId);
                    profile.put("photo", photo == null ? "" : photo);
                    profile.put("cgpa", cgpa == null ? "" : cgpa);
                    profile.put("cgpaVisible", cgpaVisible ? "true" : "false");
                }
                updatedProfiles.put(profile);
            }
            prefs.edit().putString(KEY_PROFILES, updatedProfiles.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public void updateProfileSemester(String profileKey, String semester) {
        try {
            JSONArray profiles = getProfilesArray();
            JSONArray updatedProfiles = new JSONArray();
            for (int i = 0; i < profiles.length(); i++) {
                JSONObject profile = profiles.getJSONObject(i);
                if (profile.optString("id", "").equals(profileKey)) {
                    profile.put("semester", semester == null ? "" : semester);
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
                    result.put("department", profile.optString("department", ""));
                    result.put("designation", profile.optString("designation", ""));
                    result.put("semester", profile.optString("semester", ""));
                    result.put("userId", profile.optString("userId", ""));
                    result.put("contact", profile.optString("contact", ""));
                    result.put("roll", profile.optString("roll", ""));
                    result.put("cgpa", profile.optString("cgpa", ""));
                    result.put("cgpaVisible", profile.optString("cgpaVisible", "false"));
                    result.put("email", profile.optString("email", ""));
                    result.put("photo", profile.optString("photo", ""));
                    result.put("id", profile.optString("id", ""));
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
                    teacher.put("userType", profile.optString("userType", ""));
                    teacher.put("semester", profile.optString("semester", ""));
                    teacher.put("contact", profile.optString("contact", ""));
                    teacher.put("roll", profile.optString("roll", ""));
                    teacher.put("cgpa", profile.optString("cgpa", ""));
                    teacher.put("cgpaVisible", profile.optString("cgpaVisible", "false"));
                    teacher.put("photo", profile.optString("photo", ""));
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
                    student.put("userType", profile.optString("userType", ""));
                    student.put("semester", profile.optString("semester", ""));
                    student.put("contact", profile.optString("contact", ""));
                    student.put("roll", profile.optString("roll", ""));
                    student.put("cgpa", profile.optString("cgpa", ""));
                    student.put("cgpaVisible", profile.optString("cgpaVisible", "false"));
                    student.put("photo", profile.optString("photo", ""));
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
            JSONArray existing = getProfilesArray();
            List<JSONObject> merged = new ArrayList<>();
            Map<String, Integer> indexById = new HashMap<>();
            for (int i = 0; i < existing.length(); i++) {
                JSONObject profile = existing.getJSONObject(i);
                indexById.put(profile.optString("id", ""), merged.size());
                merged.add(profile);
            }
            for (Map<String, String> p : profiles) {
                JSONObject o = new JSONObject();
                o.put("name", p.get("name") == null ? "" : p.get("name"));
                o.put("story", p.get("story") == null ? "" : p.get("story"));
                o.put("department", p.get("department") == null ? "" : p.get("department"));
                o.put("userType", p.get("userType") == null ? "" : p.get("userType"));
                o.put("designation", p.get("designation") == null ? "" : p.get("designation"));
                o.put("semester", p.get("semester") == null ? "" : p.get("semester"));
                o.put("userId", p.get("userId") == null ? "" : p.get("userId"));
                o.put("contact", p.get("contact") == null ? "" : p.get("contact"));
                o.put("roll", p.get("roll") == null ? "" : p.get("roll"));
                o.put("cgpa", p.get("cgpa") == null ? "" : p.get("cgpa"));
                o.put("cgpaVisible", p.get("cgpaVisible") == null ? "false" : p.get("cgpaVisible"));
                o.put("email", p.get("email") == null ? "" : p.get("email"));
                o.put("photo", p.get("photo") == null ? "" : p.get("photo"));
                String id = p.get("id") == null ? "" : p.get("id");
                o.put("id", id);
                Integer position = indexById.get(id);
                if (position == null) {
                    indexById.put(id, merged.size());
                    merged.add(o);
                } else {
                    merged.set(position, o);
                }
            }
            JSONArray arr = new JSONArray();
            for (JSONObject profile : merged) {
                arr.put(profile);
            }
            prefs.edit().putString(KEY_PROFILES, arr.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public void replaceProfiles(List<Map<String, String>> profiles) {
        try {
            JSONArray arr = new JSONArray();
            for (Map<String, String> p : profiles) {
                JSONObject o = new JSONObject();
                o.put("name", p.get("name") == null ? "" : p.get("name"));
                o.put("story", p.get("story") == null ? "" : p.get("story"));
                o.put("department", p.get("department") == null ? "" : p.get("department"));
                o.put("userType", p.get("userType") == null ? "" : p.get("userType"));
                o.put("designation", p.get("designation") == null ? "" : p.get("designation"));
                o.put("semester", p.get("semester") == null ? "" : p.get("semester"));
                o.put("userId", p.get("userId") == null ? "" : p.get("userId"));
                o.put("contact", p.get("contact") == null ? "" : p.get("contact"));
                o.put("roll", p.get("roll") == null ? "" : p.get("roll"));
                o.put("cgpa", p.get("cgpa") == null ? "" : p.get("cgpa"));
                o.put("cgpaVisible", p.get("cgpaVisible") == null ? "false" : p.get("cgpaVisible"));
                o.put("email", p.get("email") == null ? "" : p.get("email"));
                o.put("photo", p.get("photo") == null ? "" : p.get("photo"));
                o.put("id", p.get("id") == null ? "" : p.get("id"));
                arr.put(o);
            }
            prefs.edit().putString(KEY_PROFILES, arr.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public void saveMessages(String conversationKey, List<Map<String, String>> messages) {
        try {
            JSONArray arr = new JSONArray();
            for (Map<String, String> m : MessageCache.prepareForCache(messages)) {
                JSONObject o = new JSONObject();
                o.put("sender", m.get("sender"));
                o.put("senderKey", m.get("senderKey"));
                o.put("message", m.get("message"));
                o.put("type", m.get("type"));
                o.put("fileName", m.get("fileName"));
                arr.put(o);
            }
            prefs.edit().putString(KEY_MESSAGES_PREFIX + conversationKey, arr.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public List<Map<String, String>> getMessages(String conversationKey) {
        List<Map<String, String>> result = new ArrayList<>();
        String json = prefs.getString(KEY_MESSAGES_PREFIX + conversationKey, "[]");
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Map<String, String> m = new HashMap<>();
                m.put("sender", o.optString("sender", ""));
                m.put("senderKey", o.optString("senderKey", ""));
                m.put("message", o.optString("message", ""));
                m.put("type", o.optString("type", ""));
                m.put("fileName", o.optString("fileName", ""));
                m.put("data", "");
                result.add(m);
            }
        } catch (JSONException e) {
            return result;
        }
        return result;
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
