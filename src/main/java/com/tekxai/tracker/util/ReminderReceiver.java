package com.tekxai.tracker.util;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.tekxai.tracker.db.DatabaseHelper;
import com.tekxai.tracker.model.Attendance;
import com.tekxai.tracker.model.Report;
import com.tekxai.tracker.model.User;

public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context ctx, Intent intent) {
        SessionManager session = new SessionManager(ctx);
        if (!session.isLoggedIn() || !session.isRemindersEnabled()) return;

        DatabaseHelper db = DatabaseHelper.getInstance(ctx);
        User user = db.getUser(session.getUserId());
        if (user == null || user.isAdmin()) return;

        String type = intent.getStringExtra(ReminderScheduler.EXTRA_TYPE);
        String today = TimeUtils.today();
        Attendance att = db.getAttendance(user.id, today);

        if (ReminderScheduler.TYPE_CHECKIN.equals(type)) {
            if (att == null) {
                String firstName = (user.name != null && !user.name.trim().isEmpty())
                        ? user.name.trim().split("\\s+")[0] : "Employee";
                NotificationHelper.show(ctx, 2001, "Shift starting soon",
                        "Hi " + firstName + ", your " + user.shiftName
                                + " shift starts at " + user.shiftStart + ". Don't forget to check in.");
            }
        } else {
            if (att != null && att.isOpen()) {
                NotificationHelper.show(ctx, 2002, "Shift ended",
                        "Your shift is over. Remember to check out.");
            }
            Report r = db.getReport(user.id, today);
            if (r == null || !r.isSubmitted()) {
                NotificationHelper.show(ctx, 2003, "Daily report pending",
                        "Please submit today's agenda and daily report.");
            }
        }
        // schedule the next day's reminders
        ReminderScheduler.scheduleAll(ctx, user);
    }
}
