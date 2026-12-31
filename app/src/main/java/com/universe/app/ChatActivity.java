package com.universe.app;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.MimeTypeMap;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
public class ChatActivity extends BaseActivity 
{
    private EditText messageEditText;
    private RecyclerView messagesRecyclerView;
    private FirebaseManager firebaseManager;
    private LocalDataManager dataManager;
    private String currentUserProfileKey;
    private String otherUserProfileKey;
    private String conversationKey;
    private String cacheKey;
    private String profileName;
    private String currentUserName = "You";
    private String groupId;
    private boolean isGroup;
    private MessageAdapter adapter;
    private List<Map<String, String>> messages;
    private FirebaseManager.ListenerHandle messageListenerHandle;
    @Override
    protected void onCreate(Bundle savedInstanceState) 
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        currentUserProfileKey = getIntent().getStringExtra("currentUserProfileKey");
        otherUserProfileKey = getIntent().getStringExtra("otherUserProfileKey");
        profileName = getIntent().getStringExtra("profileName");
        currentUserName = getIntent().getStringExtra("currentUserName");
        groupId = getIntent().getStringExtra("groupId");
        isGroup = groupId != null && !groupId.isEmpty();
        if (currentUserName == null) 
        {
            currentUserName = "You";
        }
        String authUid = new AuthManager().getCurrentUid();
        if (isGroup) 
        {
            currentUserProfileKey = authUid == null ? "default_current" : authUid;
            otherUserProfileKey = "";
            conversationKey = "group_" + groupId;
        }
        else 
        {
            if (currentUserProfileKey == null || currentUserProfileKey.isEmpty()) 
            {
                currentUserProfileKey = authUid == null ? "default_current" : authUid;
            }
            if (otherUserProfileKey == null || otherUserProfileKey.isEmpty()) 
            {
                otherUserProfileKey = "default_other";
            }
            if (currentUserProfileKey.equals(otherUserProfileKey)) 
            {
                Toast.makeText(this, "You cannot message yourself", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            conversationKey = currentUserProfileKey.compareTo(otherUserProfileKey) < 0 ? currentUserProfileKey + "_" + otherUserProfileKey : otherUserProfileKey + "_" + currentUserProfileKey;
        }
        cacheKey = conversationKey;
        firebaseManager = new FirebaseManager();
        dataManager = new LocalDataManager(this);
        Map<String, String> cachedProfile = dataManager.getProfileByKey(currentUserProfileKey);
        if (cachedProfile != null && cachedProfile.get("name") != null && !cachedProfile.get("name").isEmpty())
        {
            currentUserName = cachedProfile.get("name");
        }
        firebaseManager.fetchProfileByUid(currentUserProfileKey, new FirebaseManager.ProfileListener()
        {
            @Override
            public void onResult(Map<String, String> profile)
            {
                if (profile != null && profile.get("name") != null && !profile.get("name").isEmpty())
                {
                    currentUserName = profile.get("name");
                }
            }
            @Override
            public void onError()
            {
            }
        });
        messages = new ArrayList<>();
        messageEditText = findViewById(R.id.messageEditText);
        messagesRecyclerView = findViewById(R.id.messagesRecyclerView);
        TextView chatTitle = findViewById(R.id.chatTitle);
        chatTitle.setText(profileName != null && !profileName.isEmpty() ? profileName : "Chat");
        Button sendButton = findViewById(R.id.sendButton);
        Button attachImageButton = findViewById(R.id.attachImageButton);
        Button attachFileButton = findViewById(R.id.attachFileButton);
        adapter = new MessageAdapter(messages);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        messagesRecyclerView.setLayoutManager(layoutManager);
        messagesRecyclerView.setAdapter(adapter);
        messages.addAll(dataManager.getMessages(cacheKey));
        adapter.notifyDataSetChanged();
        scrollToBottom();
        messagesRecyclerView.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (bottom < oldBottom) 
            {
                scrollToBottom();
            }
        });
        FirebaseManager.MessageListener messageListener = new FirebaseManager.MessageListener() 
        {
            @Override
            public void onMessagesChanged(List<Map<String, String>> newMessages) 
            {
                messages.clear();
                messages.addAll(newMessages);
                adapter.notifyDataSetChanged();
                dataManager.saveMessages(cacheKey, messages);
                scrollToBottom();
            }
            @Override
            public void onError() 
            {
                Toast.makeText(ChatActivity.this, "Could not load messages. Check your connection.", Toast.LENGTH_SHORT).show();
            }
        };
        if (isGroup) 
        {
            messageListenerHandle = firebaseManager.listenForGroupMessages(groupId, messageListener);
        }
        else 
        {
            messageListenerHandle = firebaseManager.listenForMessages(conversationKey, messageListener);
        }
        ActivityResultLauncher<String> imagePicker = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) 
            {
                handleImagePick(uri);
            }
        });
        ActivityResultLauncher<String> filePicker = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) 
            {
                handleFilePick(uri);
            }
        });
        attachImageButton.setOnClickListener(v -> imagePicker.launch("image/*"));
        attachFileButton.setOnClickListener(v -> filePicker.launch("*/*"));
        sendButton.setOnClickListener(v -> {
            String message = messageEditText.getText().toString().trim();
            if (message.length() > FirebaseManager.MAX_MESSAGE_LENGTH) 
            {
                Toast.makeText(this, "Message is too long", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!message.isEmpty()) 
            {
                sendButton.setEnabled(false);
                sendTextMessage(message, new FirebaseManager.ActionListener() 
                {
                    @Override
                    public void onSuccess() 
                    {
                        sendButton.setEnabled(true);
                        messageEditText.setText("");
                        scrollToBottom();
                    }
                    @Override
                    public void onError() 
                    {
                        sendButton.setEnabled(true);
                        Toast.makeText(ChatActivity.this, "Could not send message. Check your connection and try again.", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }
    private void sendTextMessage(String message, FirebaseManager.ActionListener listener) 
    {
        sendMessageInternal(message, "text", "", "", listener);
    }
    private void sendMessageInternal(String message, String type, String fileName, String data, FirebaseManager.ActionListener listener) 
    {
        if (message.length() > FirebaseManager.MAX_MESSAGE_LENGTH) 
        {
            message = message.substring(0, FirebaseManager.MAX_MESSAGE_LENGTH);
        }
        if (isGroup) 
        {
            firebaseManager.sendGroupMessage(groupId, currentUserProfileKey, currentUserName, message, type, fileName, data, listener);
        }
        else 
        {
            firebaseManager.sendMessage(conversationKey, currentUserProfileKey, otherUserProfileKey, currentUserName, message, type, fileName, data, listener);
        }
    }
    private void handleImagePick(Uri uri) 
    {
        new Thread(() -> {
            Bitmap bitmap = ImageUtils.loadScaledBitmap(this, uri, 800);
            if (bitmap == null)
            {
                runOnUiThread(() -> Toast.makeText(this, "Could not load image", Toast.LENGTH_SHORT).show());
                return;
            }
            String encoded = ImageUtils.encode(bitmap, 65);
            if (encoded.length() > 700000)
            {
                encoded = ImageUtils.encode(bitmap, 40);
            }
            if (encoded.length() > 700000)
            {
                runOnUiThread(() -> Toast.makeText(this, "Image is too large", Toast.LENGTH_SHORT).show());
                return;
            }
            String fileName = getFileName(uri, "image.jpg");
            final String finalEncoded = encoded;
            runOnUiThread(() -> sendAttachment("image", fileName, finalEncoded));
        }).start();
    }
    private void handleFilePick(Uri uri) 
    {
        new Thread(() -> {
            byte[] bytes = readBytes(uri, 400000);
            if (bytes == null)
            {
                runOnUiThread(() -> Toast.makeText(this, "File is too large or cannot be read", Toast.LENGTH_SHORT).show());
                return;
            }
            String fileName = getFileName(uri, "file");
            String encoded = Base64.encodeToString(bytes, Base64.NO_WRAP);
            runOnUiThread(() -> sendAttachment("file", fileName, encoded));
        }).start();
    }
    private void sendAttachment(String type, String fileName, String data) 
    {
        fileName = safeFileName(fileName);
        String message = type.equals("image") ? "Image" : fileName;
        sendMessageInternal(message, type, fileName, data, new FirebaseManager.ActionListener() 
        {
            @Override
            public void onSuccess() 
            {
                scrollToBottom();
            }
            @Override
            public void onError() 
            {
                Toast.makeText(ChatActivity.this, "Could not send attachment. Check your connection and try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private String getFileName(Uri uri, String fallback) 
    {
        String name = null;
        try (android.database.Cursor cursor = getContentResolver().query(uri, null, null, null, null)) 
        {
            if (cursor != null && cursor.moveToFirst()) 
            {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) 
                {
                    name = cursor.getString(index);
                }
            }
        }
        catch (Exception e) 
        {
            name = null;
        }
        if (name == null || name.isEmpty()) 
        {
            name = uri.getLastPathSegment();
        }
        if (name == null || name.isEmpty()) 
        {
            name = fallback;
        }
        return safeFileName(name);
    }
    private String safeFileName(String name) 
    {
        if (name == null) 
        {
            return "file";
        }
        name = name.replace('\\', '/');
        int slash = name.lastIndexOf('/');
        if (slash >= 0) 
        {
            name = name.substring(slash + 1);
        }
        name = name.replace("..", "_");
        name = name.replaceAll("[^A-Za-z0-9._ -]", "_");
        if (name.length() > 120) 
        {
            name = name.substring(0, 120);
        }
        if (name.trim().isEmpty() || name.equals(".")) 
        {
            return "file";
        }
        return name;
    }
    private byte[] readBytes(Uri uri, int maxBytes) 
    {
        try 
        {
            InputStream input = getContentResolver().openInputStream(uri);
            if (input == null) 
            {
                return null;
            }
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            int read;
            while ((read = input.read(chunk)) != -1) 
            {
                output.write(chunk, 0, read);
                if (output.size() > maxBytes) 
                {
                    input.close();
                    return null;
                }
            }
            input.close();
            return output.toByteArray();
        }
        catch (Exception e) 
        {
            return null;
        }
    }
    private void scrollToBottom() 
    {
        messagesRecyclerView.post(() -> {
            if (!messages.isEmpty()) 
            {
                messagesRecyclerView.scrollToPosition(messages.size() - 1);
            }
        });
    }
    private void openAttachment(String fileName, String data) 
    {
        try 
        {
            fileName = safeFileName(fileName);
            byte[] bytes = Base64.decode(data, Base64.DEFAULT);
            File directory = new File(getCacheDir(), "attachments");
            if (!directory.exists()) 
            {
                directory.mkdirs();
            }
            File file = new File(directory, fileName);
            FileOutputStream output = new FileOutputStream(file);
            output.write(bytes);
            output.close();
            Uri uri = FileProvider.getUriForFile(this, getString(R.string.file_provider_authority), file);
            String extension = MimeTypeMap.getFileExtensionFromUrl(fileName);
            String mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.toLowerCase(Locale.ROOT));
            if (mime == null) 
            {
                mime = "application/octet-stream";
            }
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, mime);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        }
        catch (ActivityNotFoundException e) 
        {
            Toast.makeText(this, "No app can open this file", Toast.LENGTH_SHORT).show();
        }
        catch (Exception e) 
        {
            Toast.makeText(this, "Could not open file", Toast.LENGTH_SHORT).show();
        }
    }
    @Override
    protected void onDestroy() 
    {
        if (messageListenerHandle != null) 
        {
            messageListenerHandle.remove();
        }
        super.onDestroy();
    }
    private class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> 
    {
        private List<Map<String, String>> messages;
        public MessageAdapter(List<Map<String, String>> messages) 
        {
            this.messages = messages;
        }
        @NonNull
        @Override
        public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) 
        {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message, parent, false);
            return new MessageViewHolder(view);
        }
        @Override
        public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) 
        {
            Map<String, String> message = messages.get(position);
            String sender = message.get("sender");
            String senderKey = message.get("senderKey");
            boolean isCurrentUser;
            if (senderKey != null && !senderKey.isEmpty()) 
            {
                isCurrentUser = senderKey.equals(currentUserProfileKey);
            }
            else 
            {
                isCurrentUser = sender != null && sender.equals(currentUserName);
            }
            holder.senderTextView.setText(sender);
            holder.imageView.setVisibility(View.GONE);
            holder.imageView.setImageDrawable(null);
            holder.messageTextView.setOnClickListener(null);
            String type = message.get("type");
            String fileName = message.get("fileName");
            String data = message.get("data");
            if ("image".equals(type) && data != null && !data.isEmpty()) 
            {
                Bitmap bitmap = ImageUtils.decode(data);
                if (bitmap != null) 
                {
                    holder.imageView.setVisibility(View.VISIBLE);
                    holder.imageView.setImageBitmap(bitmap);
                    holder.messageTextView.setText(fileName == null || fileName.isEmpty() ? "Image" : fileName);
                }
                else 
                {
                    holder.messageTextView.setText("Image");
                }
            }
            else if ("file".equals(type)) 
            {
                if (data != null && !data.isEmpty()) 
                {
                    holder.messageTextView.setText("File: " + fileName + "\nTap to open");
                    holder.messageTextView.setOnClickListener(v -> openAttachment(fileName, data));
                }
                else 
                {
                    holder.messageTextView.setText("File: " + fileName);
                }
            }
            else 
            {
                holder.messageTextView.setText(message.get("message"));
            }
            androidx.constraintlayout.widget.ConstraintLayout.LayoutParams params =
                (androidx.constraintlayout.widget.ConstraintLayout.LayoutParams) holder.messageBubble.getLayoutParams();
            if (isCurrentUser) 
            {
                params.endToEnd = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID;
                params.startToStart = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.UNSET;
                params.setMargins(0, 0, 0, 0);
                holder.messageBubble.setBackgroundResource(R.drawable.message_bubble_sender);
                holder.senderTextView.setTextColor(ContextCompat.getColor(ChatActivity.this, R.color.bubble_self_text));
            }
            else 
            {
                params.startToStart = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID;
                params.endToEnd = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.UNSET;
                params.setMargins(0, 0, 0, 0);
                holder.messageBubble.setBackgroundResource(R.drawable.message_bubble_background);
                holder.senderTextView.setTextColor(ContextCompat.getColor(ChatActivity.this, R.color.bubble_other_text));
            }
            holder.messageBubble.setLayoutParams(params);
        }
        @Override
        public int getItemCount() 
        {
            return messages.size();
        }
        class MessageViewHolder extends RecyclerView.ViewHolder 
        {
            TextView senderTextView;
            TextView messageTextView;
            ImageView imageView;
            android.view.ViewGroup messageBubble;
            public MessageViewHolder(@NonNull View itemView) 
            {
                super(itemView);
                senderTextView = itemView.findViewById(R.id.senderTextView);
                messageTextView = itemView.findViewById(R.id.messageTextView);
                imageView = itemView.findViewById(R.id.messageImageView);
                messageBubble = itemView.findViewById(R.id.messageBubble);
            }
        }
    }
}
