package com.universe.app;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class MessageCache
{
    private static final int MAX_CACHED_MESSAGES = 100;

    private MessageCache()
    {
    }

    public static List<Map<String, String>> prepareForCache(List<Map<String, String>> messages)
    {
        List<Map<String, String>> result = new ArrayList<>();
        if (messages == null || messages.isEmpty())
        {
            return result;
        }
        int start = Math.max(0, messages.size() - MAX_CACHED_MESSAGES);
        for (int i = start; i < messages.size(); i++)
        {
            Map<String, String> message = messages.get(i);
            if (message == null)
            {
                message = new HashMap<>();
            }
            Map<String, String> cached = new HashMap<>();
            cached.put("sender", valueOrEmpty(message.get("sender")));
            cached.put("senderKey", valueOrEmpty(message.get("senderKey")));
            cached.put("message", valueOrEmpty(message.get("message")));
            cached.put("type", valueOrEmpty(message.get("type")));
            cached.put("fileName", valueOrEmpty(message.get("fileName")));
            result.add(cached);
        }
        return result;
    }

    private static String valueOrEmpty(String value)
    {
        return value == null ? "" : value;
    }
}
