package com.universe.app;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AnalyticsCountingTest
{
    private static final long WEEK_MILLIS = 7L * 24L * 60L * 60L * 1000L;

    @Test
    public void profileCounterCountsTotalTeachersAndStudents()
    {
        AnalyticsCounter.ProfileCounter counter = new AnalyticsCounter.ProfileCounter();
        counter.add("Teacher");
        counter.add("Student");
        counter.add("Student");
        counter.add("Admin");
        counter.add(null);
        assertEquals(5, counter.getTotal());
        assertEquals(1, counter.getTeachers());
        assertEquals(2, counter.getStudents());
    }

    @Test
    public void profileCounterStartsAtZero()
    {
        AnalyticsCounter.ProfileCounter counter = new AnalyticsCounter.ProfileCounter();
        assertEquals(0, counter.getTotal());
        assertEquals(0, counter.getTeachers());
        assertEquals(0, counter.getStudents());
    }

    @Test
    public void messageCounterCountsMessagesAndActiveUsersInWindow()
    {
        long now = 1_800_000_000_000L;
        long cutoff = now - WEEK_MILLIS;
        AnalyticsCounter.MessageCounter counter = new AnalyticsCounter.MessageCounter(cutoff);
        counter.add("u1", now);
        counter.add("u1", now - 1000);
        counter.add("u2", cutoff);
        counter.add("u3", cutoff - 1);
        assertEquals(4, counter.getTotal());
        assertEquals(2, counter.getActiveUsers());
    }

    @Test
    public void messageCounterHandlesMissingTimestampAndSender()
    {
        long now = 1_800_000_000_000L;
        AnalyticsCounter.MessageCounter counter = new AnalyticsCounter.MessageCounter(now - WEEK_MILLIS);
        counter.add("u1", null);
        counter.add(null, now);
        assertEquals(2, counter.getTotal());
        assertEquals(0, counter.getActiveUsers());
    }

    @Test
    public void messageCounterStartsAtZero()
    {
        AnalyticsCounter.MessageCounter counter = new AnalyticsCounter.MessageCounter(0);
        assertEquals(0, counter.getTotal());
        assertEquals(0, counter.getActiveUsers());
    }
}
