package com.universe.app;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class MessageCacheTest
{
    private Map<String, String> message(String sender, String senderKey, String text, String type, String fileName, String data)
    {
        Map<String, String> message = new HashMap<>();
        message.put("sender", sender);
        message.put("senderKey", senderKey);
        message.put("message", text);
        message.put("type", type);
        message.put("fileName", fileName);
        message.put("data", data);
        return message;
    }

    @Test
    public void keepsMessagesInOrderWhenUnderLimit()
    {
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(message("Rakib", "u1", "first", "text", "", ""));
        messages.add(message("Nusrat", "u2", "second", "text", "", ""));
        messages.add(message("Rakib", "u1", "third", "text", "", ""));
        List<Map<String, String>> cached = MessageCache.prepareForCache(messages);
        assertEquals(3, cached.size());
        assertEquals("Rakib", cached.get(0).get("sender"));
        assertEquals("first", cached.get(0).get("message"));
        assertEquals("second", cached.get(1).get("message"));
        assertEquals("third", cached.get(2).get("message"));
    }

    @Test
    public void keepsOnlyLatestHundredMessages()
    {
        List<Map<String, String>> messages = new ArrayList<>();
        for (int i = 0; i < 105; i++)
        {
            messages.add(message("Rakib", "u1", "m" + i, "text", "", ""));
        }
        List<Map<String, String>> cached = MessageCache.prepareForCache(messages);
        assertEquals(100, cached.size());
        assertEquals("m5", cached.get(0).get("message"));
        assertEquals("m104", cached.get(99).get("message"));
    }

    @Test
    public void keepsAllMessagesExactlyAtLimit()
    {
        List<Map<String, String>> messages = new ArrayList<>();
        for (int i = 0; i < 100; i++)
        {
            messages.add(message("Rakib", "u1", "m" + i, "text", "", ""));
        }
        List<Map<String, String>> cached = MessageCache.prepareForCache(messages);
        assertEquals(100, cached.size());
        assertEquals("m0", cached.get(0).get("message"));
        assertEquals("m99", cached.get(99).get("message"));
    }

    @Test
    public void dropsAttachmentPayload()
    {
        List<Map<String, String>> messages = Collections.singletonList(
                message("Rakib", "u1", "Image", "image", "photo.jpg", "BASE64PAYLOAD"));
        List<Map<String, String>> cached = MessageCache.prepareForCache(messages);
        assertEquals(1, cached.size());
        assertFalse(cached.get(0).containsKey("data"));
        assertNull(cached.get(0).get("data"));
        assertEquals("image", cached.get(0).get("type"));
        assertEquals("photo.jpg", cached.get(0).get("fileName"));
        assertEquals("u1", cached.get(0).get("senderKey"));
    }

    @Test
    public void replacesMissingFieldsWithEmptyStrings()
    {
        Map<String, String> message = new HashMap<>();
        message.put("sender", "Rakib");
        List<Map<String, String>> cached = MessageCache.prepareForCache(Collections.singletonList(message));
        assertEquals("Rakib", cached.get(0).get("sender"));
        assertEquals("", cached.get(0).get("senderKey"));
        assertEquals("", cached.get(0).get("message"));
        assertEquals("", cached.get(0).get("type"));
        assertEquals("", cached.get(0).get("fileName"));
    }

    @Test
    public void handlesNullAndEmptyInputs()
    {
        assertTrue(MessageCache.prepareForCache(null).isEmpty());
        assertTrue(MessageCache.prepareForCache(new ArrayList<>()).isEmpty());
        List<Map<String, String>> withNull = new ArrayList<>();
        withNull.add(null);
        List<Map<String, String>> cached = MessageCache.prepareForCache(withNull);
        assertEquals(1, cached.size());
        assertEquals("", cached.get(0).get("sender"));
        assertEquals("", cached.get(0).get("message"));
    }

    @Test
    public void doesNotModifyInputMessages()
    {
        Map<String, String> original = message("Rakib", "u1", "Image", "image", "photo.jpg", "BASE64PAYLOAD");
        MessageCache.prepareForCache(Collections.singletonList(original));
        assertEquals("BASE64PAYLOAD", original.get("data"));
        assertEquals(6, original.size());
    }
}
