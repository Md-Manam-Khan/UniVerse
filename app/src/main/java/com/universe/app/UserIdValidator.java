package com.universe.app;

import java.util.regex.Pattern;

public final class UserIdValidator
{
    private static final Pattern USER_ID_PATTERN = Pattern.compile("[A-Za-z0-9 _.]{3,30}");

    private UserIdValidator()
    {
    }

    public static boolean isValid(String userId)
    {
        if (userId == null || userId.trim().isEmpty())
        {
            return false;
        }
        return USER_ID_PATTERN.matcher(userId).matches();
    }
}
