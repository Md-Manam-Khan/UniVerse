package com.universe.app;
import androidx.annotation.NonNull;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class FirebaseManager 
{
    private static final String DB_URL = "https://baustkhulnaapp-default-rtdb.firebaseio.com/";
    public static final int MAX_NAME_LENGTH = 60;
    public static final int MAX_STORY_LENGTH = 300;
    public static final int MAX_NOTICE_LENGTH = 500;
    public static final int MAX_MESSAGE_LENGTH = 1000;
    public static final int MAX_PHOTO_LENGTH = 300000;
    private DatabaseReference rootRef;
    public FirebaseManager() 
    {
        FirebaseDatabase database;
        try 
        {
            database = FirebaseDatabase.getInstance();
        }
        catch (IllegalStateException e) 
        {
            database = FirebaseDatabase.getInstance(DB_URL);
        }
        rootRef = database.getReference();
    }
    public interface ActionListener 
    {
        void onSuccess();
        void onError();
    }
    public interface NoticeListener 
    {
        void onNoticeChanged(String noticeText);
    }
    public interface AdminCheckListener 
    {
        void onResult(boolean isAdmin);
        void onError();
    }
    public interface ProfilesListener 
    {
        void onResult(List<Map<String, String>> profiles);
        void onError();
    }
    public interface ProfileListener 
    {
        void onResult(Map<String, String> profile);
        void onError();
    }
    public interface IncomingMessageListener 
    {
        void onResult(String senderName, long timestamp);
    }
    public interface MessageListener 
    {
        void onMessagesChanged(List<Map<String, String>> messages);
        void onError();
    }
    public interface ListenerHandle 
    {
        void remove();
    }
    public interface GroupsListener 
    {
        void onResult(List<Map<String, String>> groups);
        void onError();
    }
    public interface AnalyticsListener 
    {
        void onResult(Map<String, String> stats);
        void onError();
    }
    public void postNotice(String message, String date, long timestamp, final ActionListener listener) 
    {
        if (!isValidText(message, MAX_NOTICE_LENGTH)) 
        {
            listener.onError();
            return;
        }
        DatabaseReference noticeRef = rootRef.child("notices").push();
        Map<String, Object> notice = new HashMap<>();
        notice.put("message", message);
        notice.put("date", date);
        notice.put("timestamp", timestamp);
        noticeRef.setValue(notice, (error, ref) -> {
            if (error == null) 
            {
                listener.onSuccess();
            }
            else 
            {
                listener.onError();
            }
        });
    }
    public ListenerHandle listenForLatestNotice(final NoticeListener listener) 
    {
        final DatabaseReference noticesRef = rootRef.child("notices");
        final ValueEventListener valueListener = new ValueEventListener() 
        {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) 
            {
                List<long[]> order = new ArrayList<>();
                List<String> messages = new ArrayList<>();
                List<String> dates = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) 
                {
                    Long timestamp = child.child("timestamp").getValue(Long.class);
                    String message = child.child("message").getValue(String.class);
                    String date = child.child("date").getValue(String.class);
                    if (timestamp != null && message != null) 
                    {
                        messages.add(message);
                        dates.add(date);
                        order.add(new long[]{timestamp, messages.size() - 1});
                    }
                }
                Collections.sort(order, (a, b) -> Long.compare(b[0], a[0]));
                if (order.isEmpty()) 
                {
                    listener.onNoticeChanged("No notices yet.");
                    return;
                }
                StringBuilder builder = new StringBuilder();
                int limit = Math.min(3, order.size());
                for (int i = 0; i < limit; i++) 
                {
                    int index = (int) order.get(i)[1];
                    if (i > 0) 
                    {
                        builder.append("\n\n");
                    }
                    builder.append(dates.get(index)).append(": ").append(messages.get(index));
                }
                listener.onNoticeChanged(builder.toString());
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) 
            {
                listener.onNoticeChanged("No notices yet.");
            }
        };
        noticesRef.addValueEventListener(valueListener);
        return () -> noticesRef.removeEventListener(valueListener);
    }
    public void checkIsAdmin(String uid, final AdminCheckListener listener) 
    {
        if (uid == null || uid.isEmpty()) 
        {
            listener.onResult(false);
            return;
        }
        rootRef.child("admins").child(uid).addListenerForSingleValueEvent(new ValueEventListener() 
        {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) 
            {
                Boolean isAdmin = snapshot.getValue(Boolean.class);
                listener.onResult(Boolean.TRUE.equals(isAdmin));
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) 
            {
                listener.onError();
            }
        });
    }
    public void saveProfile(String uid, String name, String story, String department, String userType, String designation, String semester, String userId, String contact, String roll, String email, final ActionListener listener) 
    {
        String safeRoll = roll == null ? "" : roll.trim();
        if (uid == null || uid.isEmpty() || !uid.matches("[A-Za-z0-9]+") || !isValidText(name, MAX_NAME_LENGTH) || story == null || story.length() > MAX_STORY_LENGTH || !UserIdValidator.isValid(userId) || !StudentInfo.isValidContact(contact) || (!safeRoll.isEmpty() && !StudentInfo.isValidRoll(safeRoll))) 
        {
            listener.onError();
            return;
        }
        DatabaseReference profileRef = rootRef.child("profiles").child(uid);
        Map<String, Object> profile = new HashMap<>();
        profile.put("uid", uid);
        profile.put("name", name);
        profile.put("story", story);
        profile.put("department", department);
        profile.put("userType", userType);
        profile.put("designation", designation);
        profile.put("semester", semester);
        profile.put("userId", userId == null ? "" : userId);
        profile.put("contact", contact.trim());
        profile.put("roll", safeRoll);
        profile.put("cgpa", "");
        profile.put("cgpaVisible", false);
        profile.put("email", email == null ? "" : email);
        profile.put("photo", "");
        profileRef.setValue(profile, (error, ref) -> {
            if (error == null) 
            {
                listener.onSuccess();
            }
            else 
            {
                listener.onError();
            }
        });
    }
    public void updateProfileDetails(String uid, String name, String story, String userId, String photo, String cgpa, boolean cgpaVisible, final ActionListener listener) 
    {
        String safeCgpa = cgpa == null ? "" : cgpa.trim();
        if (uid == null || uid.isEmpty() || !isValidText(name, MAX_NAME_LENGTH) || story == null || story.length() > MAX_STORY_LENGTH || !UserIdValidator.isValid(userId) || photo == null || photo.length() > MAX_PHOTO_LENGTH || (!safeCgpa.isEmpty() && !StudentInfo.isValidCgpa(safeCgpa))) 
        {
            listener.onError();
            return;
        }
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("story", story);
        updates.put("userId", userId);
        updates.put("photo", photo);
        updates.put("cgpa", safeCgpa);
        updates.put("cgpaVisible", cgpaVisible);
        rootRef.child("profiles").child(uid).updateChildren(updates, (error, ref) -> {
            if (error == null) 
            {
                listener.onSuccess();
            }
            else 
            {
                listener.onError();
            }
        });
    }
    public void updateSemester(String uid, String semester, final ActionListener listener) 
    {
        if (uid == null || uid.isEmpty() || !StudentInfo.isValidSemester(semester)) 
        {
            listener.onError();
            return;
        }
        Map<String, Object> updates = new HashMap<>();
        updates.put("semester", semester.trim());
        rootRef.child("profiles").child(uid).updateChildren(updates, (error, ref) -> {
            if (error == null) 
            {
                listener.onSuccess();
            }
            else 
            {
                listener.onError();
            }
        });
    }
    public void fetchProfileByUid(String uid, final ProfileListener listener) 
    {
        if (uid == null || uid.isEmpty()) 
        {
            listener.onResult(null);
            return;
        }
        rootRef.child("profiles").child(uid).addListenerForSingleValueEvent(new ValueEventListener() 
        {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) 
            {
                if (!snapshot.exists()) 
                {
                    listener.onResult(null);
                    return;
                }
                listener.onResult(readProfile(snapshot));
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) 
            {
                listener.onError();
            }
        });
    }
    public void fetchAllProfiles(final ProfilesListener listener) 
    {
        rootRef.child("profiles").addListenerForSingleValueEvent(new ValueEventListener() 
        {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) 
            {
                List<Map<String, String>> profiles = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) 
                {
                    profiles.add(readProfile(child));
                }
                listener.onResult(profiles);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) 
            {
                listener.onError();
            }
        });
    }
    private Map<String, String> readProfile(DataSnapshot snapshot) 
    {
        Map<String, String> profile = new HashMap<>();
        profile.put("name", stringOrEmpty(snapshot.child("name").getValue()));
        profile.put("story", stringOrEmpty(snapshot.child("story").getValue()));
        profile.put("department", stringOrEmpty(snapshot.child("department").getValue()));
        profile.put("userType", stringOrEmpty(snapshot.child("userType").getValue()));
        profile.put("designation", stringOrEmpty(snapshot.child("designation").getValue()));
        profile.put("semester", stringOrEmpty(snapshot.child("semester").getValue()));
        profile.put("userId", stringOrEmpty(snapshot.child("userId").getValue()));
        profile.put("contact", stringOrEmpty(snapshot.child("contact").getValue()));
        profile.put("roll", stringOrEmpty(snapshot.child("roll").getValue()));
        profile.put("cgpa", stringOrEmpty(snapshot.child("cgpa").getValue()));
        profile.put("cgpaVisible", stringOrEmpty(snapshot.child("cgpaVisible").getValue()));
        profile.put("email", stringOrEmpty(snapshot.child("email").getValue()));
        profile.put("photo", stringOrEmpty(snapshot.child("photo").getValue()));
        profile.put("id", snapshot.getKey());
        return profile;
    }
    private String stringOrEmpty(Object value) 
    {
        return value == null ? "" : String.valueOf(value);
    }
    private boolean isValidText(String value, int maxLength) 
    {
        return value != null && !value.trim().isEmpty() && value.length() <= maxLength;
    }
    public ListenerHandle listenForLatestIncomingMessage(String myProfileKey, final IncomingMessageListener listener) 
    {
        if (myProfileKey == null || myProfileKey.isEmpty()) 
        {
            listener.onResult(null, 0);
            return () -> {
            };
        }
        final DatabaseReference notificationsRef = rootRef.child("notifications").child(myProfileKey);
        final ValueEventListener valueListener = new ValueEventListener() 
        {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) 
            {
                String latestSender = null;
                long latestTimestamp = -1;
                for (DataSnapshot child : snapshot.getChildren()) 
                {
                    String sender = child.child("sender").getValue(String.class);
                    Long timestamp = child.child("timestamp").getValue(Long.class);
                    if (sender != null && timestamp != null && timestamp > latestTimestamp) 
                    {
                        latestTimestamp = timestamp;
                        latestSender = sender;
                    }
                }
                if (latestSender == null) 
                {
                    listener.onResult(null, 0);
                }
                else 
                {
                    listener.onResult(latestSender, latestTimestamp);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) 
            {
                listener.onResult(null, 0);
            }
        };
        notificationsRef.addValueEventListener(valueListener);
        return () -> notificationsRef.removeEventListener(valueListener);
    }
    public void sendMessage(String conversationKey, String myUid, String otherUid, String sender, String message, String type, String fileName, String data, final ActionListener listener) 
    {
        if (conversationKey == null || conversationKey.isEmpty() || myUid == null || myUid.isEmpty() || !isValidText(sender, MAX_NAME_LENGTH) || !isValidText(message, MAX_MESSAGE_LENGTH)) 
        {
            listener.onError();
            return;
        }
        DatabaseReference msgRef = rootRef.child("messages").child(conversationKey).push();
        long timestamp = System.currentTimeMillis();
        Map<String, Object> msg = buildMessageMap(sender, myUid, message, type, fileName, data, timestamp);
        msgRef.setValue(msg, (error, ref) -> {
            if (error == null) 
            {
                if (otherUid != null && !otherUid.isEmpty() && !otherUid.equals(myUid)) 
                {
                    Map<String, Object> notification = new HashMap<>();
                    notification.put("from", myUid);
                    notification.put("sender", sender);
                    notification.put("timestamp", timestamp);
                    rootRef.child("notifications").child(otherUid).child(myUid).setValue(notification);
                }
                listener.onSuccess();
            }
            else 
            {
                listener.onError();
            }
        });
    }
    public void sendGroupMessage(String groupId, String myUid, String sender, String message, String type, String fileName, String data, final ActionListener listener) 
    {
        if (groupId == null || groupId.isEmpty() || myUid == null || myUid.isEmpty() || !isValidText(sender, MAX_NAME_LENGTH) || !isValidText(message, MAX_MESSAGE_LENGTH)) 
        {
            listener.onError();
            return;
        }
        DatabaseReference msgRef = rootRef.child("groups").child(groupId).child("messages").push();
        long timestamp = System.currentTimeMillis();
        Map<String, Object> msg = buildMessageMap(sender, myUid, message, type, fileName, data, timestamp);
        msgRef.setValue(msg, (error, ref) -> {
            if (error == null) 
            {
                listener.onSuccess();
            }
            else 
            {
                listener.onError();
            }
        });
    }
    private Map<String, Object> buildMessageMap(String sender, String senderUid, String message, String type, String fileName, String data, long timestamp) 
    {
        Map<String, Object> msg = new HashMap<>();
        msg.put("sender", sender);
        msg.put("senderUid", senderUid);
        msg.put("message", message);
        msg.put("type", type == null ? "text" : type);
        msg.put("fileName", fileName == null ? "" : fileName);
        msg.put("data", data == null ? "" : data);
        msg.put("timestamp", timestamp);
        return msg;
    }
    public ListenerHandle listenForMessages(String conversationKey, final MessageListener listener) 
    {
        return listenForMessagePath(rootRef.child("messages").child(conversationKey), listener);
    }
    public ListenerHandle listenForGroupMessages(String groupId, final MessageListener listener) 
    {
        return listenForMessagePath(rootRef.child("groups").child(groupId).child("messages"), listener);
    }
    private ListenerHandle listenForMessagePath(DatabaseReference path, final MessageListener listener) 
    {
        final ValueEventListener valueListener = new ValueEventListener() 
        {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) 
            {
                List<Map<String, String>> messages = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) 
                {
                    Map<String, String> msg = new HashMap<>();
                    msg.put("sender", stringOrEmpty(child.child("sender").getValue()));
                    msg.put("senderKey", stringOrEmpty(child.child("senderUid").getValue()));
                    msg.put("message", stringOrEmpty(child.child("message").getValue()));
                    msg.put("type", stringOrEmpty(child.child("type").getValue()));
                    msg.put("fileName", stringOrEmpty(child.child("fileName").getValue()));
                    msg.put("data", stringOrEmpty(child.child("data").getValue()));
                    messages.add(msg);
                }
                listener.onMessagesChanged(messages);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) 
            {
                listener.onError();
            }
        };
        path.addValueEventListener(valueListener);
        return () -> path.removeEventListener(valueListener);
    }
    public ListenerHandle listenForGroups(final GroupsListener listener) 
    {
        final DatabaseReference groupsRef = rootRef.child("groups");
        final ValueEventListener valueListener = new ValueEventListener() 
        {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) 
            {
                List<Map<String, String>> groups = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) 
                {
                    DataSnapshot info = child.child("info");
                    String name = info.child("name").getValue(String.class);
                    if (name != null && !name.isEmpty()) 
                    {
                        Map<String, String> group = new HashMap<>();
                        group.put("id", child.getKey());
                        group.put("name", name);
                        groups.add(group);
                    }
                }
                listener.onResult(groups);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) 
            {
                listener.onError();
            }
        };
        groupsRef.addValueEventListener(valueListener);
        return () -> groupsRef.removeEventListener(valueListener);
    }
    public void createGroup(String name, String createdBy, final ActionListener listener) 
    {
        if (!isValidText(name, 40) || createdBy == null || createdBy.isEmpty()) 
        {
            listener.onError();
            return;
        }
        String groupId = rootRef.child("groups").push().getKey();
        if (groupId == null) 
        {
            listener.onError();
            return;
        }
        Map<String, Object> info = new HashMap<>();
        info.put("name", name);
        info.put("createdBy", createdBy);
        info.put("createdAt", System.currentTimeMillis());
        rootRef.child("groups").child(groupId).child("info").setValue(info, (error, ref) -> {
            if (error == null) 
            {
                listener.onSuccess();
            }
            else 
            {
                listener.onError();
            }
        });
    }
    public void fetchAnalytics(final AnalyticsListener listener) 
    {
        rootRef.child("profiles").addListenerForSingleValueEvent(new ValueEventListener() 
        {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) 
            {
                final AnalyticsCounter.ProfileCounter profileCounter = new AnalyticsCounter.ProfileCounter();
                for (DataSnapshot child : snapshot.getChildren()) 
                {
                    profileCounter.add(child.child("userType").getValue(String.class));
                }
                rootRef.child("notices").addListenerForSingleValueEvent(new ValueEventListener() 
                {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot noticeSnapshot) 
                    {
                        final int noticeCount = (int) noticeSnapshot.getChildrenCount();
                        rootRef.child("messages").addListenerForSingleValueEvent(new ValueEventListener() 
                        {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot messageSnapshot) 
                            {
                                long cutoff = System.currentTimeMillis() - 7L * 24L * 60L * 60L * 1000L;
                                final AnalyticsCounter.MessageCounter messageCounter = new AnalyticsCounter.MessageCounter(cutoff);
                                countMessages(messageSnapshot, messageCounter);
                                rootRef.child("groups").addListenerForSingleValueEvent(new ValueEventListener() 
                                {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot groupSnapshot) 
                                    {
                                        int groupCount = 0;
                                        for (DataSnapshot group : groupSnapshot.getChildren()) 
                                        {
                                            if (group.hasChild("info") || group.hasChild("messages")) 
                                            {
                                                groupCount++;
                                            }
                                            countMessages(group.child("messages"), messageCounter);
                                        }
                                        Map<String, String> stats = new HashMap<>();
                                        stats.put("Total users", String.valueOf(profileCounter.getTotal()));
                                        stats.put("Teachers", String.valueOf(profileCounter.getTeachers()));
                                        stats.put("Students", String.valueOf(profileCounter.getStudents()));
                                        stats.put("Notices", String.valueOf(noticeCount));
                                        stats.put("Messages", String.valueOf(messageCounter.getTotal()));
                                        stats.put("Active users (7 days)", String.valueOf(messageCounter.getActiveUsers()));
                                        stats.put("Groups and channels", String.valueOf(groupCount));
                                        listener.onResult(stats);
                                    }
                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) 
                                    {
                                        listener.onError();
                                    }
                                });
                            }
                            @Override
                            public void onCancelled(@NonNull DatabaseError error) 
                            {
                                listener.onError();
                            }
                        });
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) 
                    {
                        listener.onError();
                    }
                });
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) 
            {
                listener.onError();
            }
        });
    }
    private void countMessages(DataSnapshot snapshot, AnalyticsCounter.MessageCounter counter) 
    {
        for (DataSnapshot child : snapshot.getChildren()) 
        {
            boolean hasMessage = child.hasChild("message");
            boolean hasSenderUid = child.hasChild("senderUid");
            if (hasMessage && hasSenderUid) 
            {
                String senderUid = child.child("senderUid").getValue(String.class);
                Long timestamp = child.child("timestamp").getValue(Long.class);
                counter.add(senderUid, timestamp);
            }
            else 
            {
                countMessages(child, counter);
            }
        }
    }
}
