package com.universe.app;

public final class StudentInfo
{
    private StudentInfo()
    {
    }

    public static int levelForSemester(String semester)
    {
        int value = parseSemester(semester);
        if (value == 0)
        {
            return 0;
        }
        return (value + 1) / 2;
    }

    public static int termForSemester(String semester)
    {
        int value = parseSemester(semester);
        if (value == 0)
        {
            return 0;
        }
        return value % 2 == 1 ? 1 : 2;
    }

    public static boolean isValidSemester(String semester)
    {
        return parseSemester(semester) != 0;
    }

    public static boolean isValidCgpa(String cgpa)
    {
        return cgpa != null && cgpa.trim().matches("^([0-3](\\.[0-9]{1,2})?|4(\\.0{1,2})?)$");
    }

    public static boolean isValidContact(String contact)
    {
        return contact != null && contact.trim().matches("^[0-9+ -]{7,20}$");
    }

    public static boolean isValidRoll(String roll)
    {
        return roll != null && roll.trim().matches("^[A-Za-z0-9-]{3,30}$");
    }

    public static String profileHeader(String userId, String semester)
    {
        String safeUserId = userId == null || userId.trim().isEmpty() ? "-" : userId.trim();
        String header = "@" + safeUserId;
        if (isValidSemester(semester))
        {
            header += ".Level:" + levelForSemester(semester) + ".Term:" + termForSemester(semester);
        }
        return header;
    }

    private static int parseSemester(String semester)
    {
        if (semester == null)
        {
            return 0;
        }
        String trimmed = semester.trim();
        if (!trimmed.matches("[1-8]"))
        {
            return 0;
        }
        return Integer.parseInt(trimmed);
    }
}
