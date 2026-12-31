package com.universe.app;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UserIdValidatorTest
{
    private String repeat(String value, int count)
    {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < count; i++)
        {
            builder.append(value);
        }
        return builder.toString();
    }

    @Test
    public void acceptsValidUserIds()
    {
        assertTrue(UserIdValidator.isValid("abc"));
        assertTrue(UserIdValidator.isValid("Rakib_01"));
        assertTrue(UserIdValidator.isValid("Rakib Hasan"));
        assertTrue(UserIdValidator.isValid("student.2026"));
        assertTrue(UserIdValidator.isValid("A_B c.d 123"));
        assertTrue(UserIdValidator.isValid(repeat("a", 30)));
    }

    @Test
    public void rejectsTooShortIds()
    {
        assertFalse(UserIdValidator.isValid(""));
        assertFalse(UserIdValidator.isValid("ab"));
        assertFalse(UserIdValidator.isValid(" a"));
    }

    @Test
    public void rejectsBlankIds()
    {
        assertFalse(UserIdValidator.isValid("   "));
        assertFalse(UserIdValidator.isValid(" "));
    }

    @Test
    public void rejectsTooLongIds()
    {
        assertFalse(UserIdValidator.isValid(repeat("a", 31)));
    }

    @Test
    public void rejectsInvalidCharacters()
    {
        assertFalse(UserIdValidator.isValid("rakib-01"));
        assertFalse(UserIdValidator.isValid("rakib@bu"));
        assertFalse(UserIdValidator.isValid("rakib/01"));
        assertFalse(UserIdValidator.isValid("rakib#1"));
        assertFalse(UserIdValidator.isValid("rakib,01"));
        assertFalse(UserIdValidator.isValid("rakib\n01"));
    }

    @Test
    public void rejectsNull()
    {
        assertFalse(UserIdValidator.isValid(null));
    }
}
