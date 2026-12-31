package com.universe.app;

import java.util.HashSet;
import java.util.Set;

public final class AnalyticsCounter
{
    private AnalyticsCounter()
    {
    }

    public static final class ProfileCounter
    {
        private int total;
        private int teachers;
        private int students;

        public void add(String userType)
        {
            total++;
            if ("Teacher".equals(userType))
            {
                teachers++;
            }
            else if ("Student".equals(userType))
            {
                students++;
            }
        }

        public int getTotal()
        {
            return total;
        }

        public int getTeachers()
        {
            return teachers;
        }

        public int getStudents()
        {
            return students;
        }
    }

    public static final class MessageCounter
    {
        private final long cutoff;
        private final Set<String> activeUsers = new HashSet<>();
        private int total;

        public MessageCounter(long cutoff)
        {
            this.cutoff = cutoff;
        }

        public void add(String senderUid, Long timestamp)
        {
            total++;
            if (senderUid != null && timestamp != null && timestamp >= cutoff)
            {
                activeUsers.add(senderUid);
            }
        }

        public int getTotal()
        {
            return total;
        }

        public int getActiveUsers()
        {
            return activeUsers.size();
        }
    }
}
