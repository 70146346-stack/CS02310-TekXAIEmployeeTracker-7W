package com.tekxai.tracker.util;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.tekxai.tracker.model.User;

import java.util.Calendar;

/**
 * Schedules two daily reminders for employees:
 *  - check-in reminder, 5 minutes before the shift starts
 *  - check-out / daily report reminder, when the shift ends
 * Each alarm re-schedules the next day when it fires (see ReminderReceiver).
 */
public final class ReminderScheduler {
    private ReminderScheduler() {}

    public static final String EXTRA_TYPE = "type";
    public static final String TYPE_CHECKIN = "checkin";
    public static final String TYPE_CHECKOUT = "checkout";
    private static final int CODE_CHECKIN = 1001;
    private static final int CODE_CHECKOUT = 1002;

    public static void scheduleAll(Context ctx, User user) {
        if (user == null || user.isAdmin()) return;
        scheduleOne(ctx, TYPE_CHECKIN, CODE_CHECKIN, TimeUtils.parseHm(user.shiftStart) - 5);
        scheduleOne(ctx, TYPE_CHECKOUT, CODE_CHECKOUT, TimeUtils.parseHm(user.shiftEnd));
    }

    public static void cancelAll(Context ctx) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        am.cancel(pending(ctx, TYPE_CHECKIN, CODE_CHECKIN));
        am.cancel(pending(ctx, TYPE_CHECKOUT, CODE_CHECKOUT));
    }

    private static void scheduleOne(Context ctx, String type, int code, int minuteOfDay) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        am.set(AlarmManager.RTC_WAKEUP, nextTrigger(minuteOfDay), pending(ctx, type, code));
    }

    private static PendingIntent pending(Context ctx, String type, int code) {
        Intent i = new Intent(ctx, ReminderReceiver.class);
        i.putExtra(EXTRA_TYPE, type);
        return PendingIntent.getBroadcast(ctx, code, i,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    private static long nextTrigger(int minuteOfDay) {
        int m = ((minuteOfDay % 1440) + 1440) % 1440;
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, m / 60);
        c.set(Calendar.MINUTE, m % 60);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        if (c.getTimeInMillis() <= System.currentTimeMillis() + 1000) {
            c.add(Calendar.DAY_OF_YEAR, 1);
        }
        return c.getTimeInMillis();
    }
}
