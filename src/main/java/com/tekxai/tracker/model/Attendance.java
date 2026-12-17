package com.tekxai.tracker.model;

public class Attendance {
    public int id;
    public int userId;
    public String date;      // yyyy-MM-dd
    public long checkIn;     // epoch millis
    public long checkOut;    // 0 while the session is still open
    public long breakMs;     // finished breaks
    public long breakStart;  // 0 when not on break
    public long idleMs;

    public boolean isOpen() {
        return checkOut == 0;
    }

    public boolean isOnBreak() {
        return isOpen() && breakStart > 0;
    }

    public long totalBreakMs() {
        long total = breakMs;
        if (isOnBreak()) total += System.currentTimeMillis() - breakStart;
        return total;
    }

    /** Working time = (end - checkIn) - breaks. */
    public long workedMs() {
        long end = isOpen() ? System.currentTimeMillis() : checkOut;
        return Math.max(0, end - checkIn - totalBreakMs());
    }

    public long productiveMs() {
        return Math.max(0, workedMs() - idleMs);
    }
}
