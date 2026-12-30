package com.universe.app;
import androidx.annotation.NonNull;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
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
    private DatabaseReference rootRef;
    public FirebaseManager() 
    {
        rootRef = FirebaseDatabase.getInstance(DB_URL).getReference();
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
        void onResult(String senderName, String messageText);
    }
    public interface MessageListener 
    {
        void onMessagesChanged(List<Map<String, String>> messages);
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
    public void listenForLatestNotice(final NoticeListener listener) 
    {
        rootRef.child("notices").addValueEventListener(new ValueEventListener() 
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
                order.sort((a, b) -> Long.compare(b[0], a[0]));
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
        });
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
    public void saveProfile(String uid, String name, String story, String department, String userType, String designation, String semester, String userId, String email, final ActionListener listener) 
    {
        if (uid == null || uid.isEmpty() || !uid.matches("[A-Za-z0-9]+") || !isValidText(name, MAX_NAME_LENGTH) || story == null || story.length() > MAX_STORY_LENGTH) 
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
        profile.put("email", email == null ? "" : email);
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
    public void updateName(String uid, String name, final ActionListener listener) 
    {
        if (uid == null || uid.isEmpty() || !isValidText(name, MAX_NAME_LENGTH)) 
        {
            listener.onError();
            return;
        }
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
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
    public void updateProfileInfo(String uid, String name, String story, final ActionListener listener) 
    {
        if (uid == null || uid.isEmpty() || !isValidText(name, MAX_NAME_LENGTH) || story == null || story.length() > MAX_STORY_LENGTH) 
        {
            listener.onError();
            return;
        }
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("story", story);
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
        profile.put("email", stringOrEmpty(snapshot.child("email").getValue()));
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
    public void listenForLatestIncomingMessage(String myProfileKey, final IncomingMessageListener listener) 
    {
        if (myProfileKey == null || myProfileKey.isEmpty()) 
        {
            listener.onResult(null, null);
            return;
        }
        rootRef.child("notifications").child(myProfileKey).addValueEventListener(new ValueEventListener() 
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
                listener.onResult(latestSender, null);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) 
            {
                listener.onResult(null, null);
            }
        });
    }
    public void sendMessage(String conversationKey, String myUid, String otherUid, String sender, String message, final ActionListener listener) 
    {
        if (conversationKey == null || conversationKey.isEmpty() || myUid == null || myUid.isEmpty() || !isValidText(sender, MAX_NAME_LENGTH) || !isValidText(message, MAX_MESSAGE_LENGTH)) 
        {
            listener.onError();
            return;
        }
        DatabaseReference msgRef = rootRef.child("messages").child(conversationKey).push();
        long timestamp = System.currentTimeMillis();
        Map<String, Object> msg = new HashMap<>();
        msg.put("sender", sender);
        msg.put("senderUid", myUid);
        msg.put("message", message);
        msg.put("timestamp", timestamp);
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
    public void listenForMessages(String conversationKey, final MessageListener listener) 
    {
        rootRef.child("messages").child(conversationKey).addValueEventListener(new ValueEventListener() 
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
                    messages.add(msg);
                }
                listener.onMessagesChanged(messages);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) 
            {
            }
        });
    }
}
