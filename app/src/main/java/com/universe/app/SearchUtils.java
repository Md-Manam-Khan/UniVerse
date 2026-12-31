package com.universe.app;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class SearchUtils
{
    private SearchUtils()
    {
    }

    public static List<Map<String, String>> filterProfiles(List<Map<String, String>> profiles, String query, String excludedKey)
    {
        List<Map<String, String>> result = new ArrayList<>();
        if (profiles == null)
        {
            return result;
        }
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        for (Map<String, String> profile : profiles)
        {
            if (profile == null)
            {
                continue;
            }
            String key = profile.get("key");
            if (excludedKey != null && excludedKey.equals(key))
            {
                continue;
            }
            String userId = lower(profile.get("userId"));
            String name = lower(profile.get("name"));
            if (normalizedQuery.isEmpty() || userId.contains(normalizedQuery) || name.contains(normalizedQuery))
            {
                result.add(profile);
            }
        }
        return result;
    }

    public static int nextPageEnd(int shownCount, int totalSize, int pageSize)
    {
        int safeTotal = Math.max(0, totalSize);
        int safeShown = Math.max(0, Math.min(shownCount, safeTotal));
        if (pageSize <= 0)
        {
            return safeShown;
        }
        long end = (long) safeShown + pageSize;
        return (int) Math.min(end, safeTotal);
    }

    public static boolean hasMore(int shownCount, int totalSize)
    {
        return shownCount < totalSize;
    }

    public static String displayLabel(Map<String, String> profile)
    {
        if (profile == null)
        {
            return "";
        }
        String userId = profile.get("userId");
        String label;
        if (userId != null && !userId.isEmpty())
        {
            label = userId;
        }
        else
        {
            String name = profile.get("name");
            label = name == null ? "" : name;
        }
        String semester = profile.get("semester");
        if (StudentInfo.isValidSemester(semester))
        {
            label += ".Level:" + StudentInfo.levelForSemester(semester) + ".Term:" + StudentInfo.termForSemester(semester);
        }
        return label;
    }

    private static String lower(String value)
    {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }
}
