package com.tekxai.tracker.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tekxai.tracker.LeaveActivity;
import com.tekxai.tracker.R;
import com.tekxai.tracker.db.DatabaseHelper;
import com.tekxai.tracker.model.Attendance;
import com.tekxai.tracker.model.User;
import com.tekxai.tracker.util.SessionManager;
import com.tekxai.tracker.util.TimeUtils;
import com.tekxai.tracker.util.UiUtils;

import java.util.List;

public class DashboardFragment extends Fragment {

    private DatabaseHelper db;
    private User user;
    private Attendance today;

    private TextView tvGreeting, tvStatus, tvHours, tvMins, tvSecs, tvProgress, tvEmptyRecent;
    private ProgressBar progressDay;
    private Button btnCheckIn, btnBreak, btnCheckOut, btnLeaves;
    private LinearLayout statsContainer, teamContainer;
    private View cardTracker, cardRecent, cardTeam;
    private RecyclerView rvRecent;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            updateTimer();
            handler.postDelayed(this, 1000);
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_dashboard, container, false);
        db = DatabaseHelper.getInstance(requireContext());

        tvGreeting = v.findViewById(R.id.tvGreeting);
        tvStatus = v.findViewById(R.id.tvStatus);
        tvHours = v.findViewById(R.id.tvHours);
        tvMins = v.findViewById(R.id.tvMins);
        tvSecs = v.findViewById(R.id.tvSecs);
        tvProgress = v.findViewById(R.id.tvProgress);
        tvEmptyRecent = v.findViewById(R.id.tvEmptyRecent);
        progressDay = v.findViewById(R.id.progressDay);
        btnCheckIn = v.findViewById(R.id.btnCheckIn);
        btnBreak = v.findViewById(R.id.btnBreak);
        btnCheckOut = v.findViewById(R.id.btnCheckOut);
        btnLeaves = v.findViewById(R.id.btnLeaves);
        btnLeaves.setOnClickListener(x -> startActivity(new Intent(requireContext(), LeaveActivity.class)));
        statsContainer = v.findViewById(R.id.statsContainer);
        teamContainer = v.findViewById(R.id.teamContainer);
        cardTracker = v.findViewById(R.id.cardTracker);
        cardRecent = v.findViewById(R.id.cardRecent);
        cardTeam = v.findViewById(R.id.cardTeam);
        rvRecent = v.findViewById(R.id.rvRecent);
        rvRecent.setLayoutManager(new LinearLayoutManager(requireContext()));

        btnCheckIn.setOnClickListener(x -> {
            if (user == null) return;
            if (today == null) {
                today = db.checkIn(user.id);
                load();
            }
        });
        btnBreak.setOnClickListener(x -> {
            if (user == null || today == null || !today.isOpen()) return;
            if (today.isOnBreak()) {
                today.breakMs += System.currentTimeMillis() - today.breakStart;
                today.breakStart = 0;
            } else {
                today.breakStart = System.currentTimeMillis();
            }
            db.updateAttendance(today);
            load();
        });
        btnCheckOut.setOnClickListener(x -> {
            if (user == null || today == null || !today.isOpen()) return;
            if (today.isOnBreak()) {
                today.breakMs += System.currentTimeMillis() - today.breakStart;
                today.breakStart = 0;
            }
            today.checkOut = System.currentTimeMillis();
            db.updateAttendance(today);
            load();
        });
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
        handler.removeCallbacks(ticker);
        handler.post(ticker);
    }

    @Override
    public void onPause() {
        super.onPause();
        handler.removeCallbacks(ticker);
    }

    private void load() {
        if (!isAdded()) return;
        user = db.getUser(new SessionManager(requireContext()).getUserId());
        if (user == null) return;
        today = db.getAttendance(user.id, TimeUtils.today());
        tvGreeting.setText("Welcome back, " + user.name);
        if (user.isAdmin()) {
            int pending = db.countPendingLeaves();
            btnLeaves.setText(pending > 0 ? "Leave Approvals (" + pending + " pending)" : "Leave Approvals");
        } else {
            btnLeaves.setText("Leave Requests");
        }

        if (user.isAdmin()) {
            statsContainer.setVisibility(View.GONE);
            cardTracker.setVisibility(View.GONE);
            cardRecent.setVisibility(View.GONE);
            cardTeam.setVisibility(View.VISIBLE);
            loadTeam();
            return;
        } else {
            statsContainer.setVisibility(View.VISIBLE);
            cardTracker.setVisibility(View.VISIBLE);
            cardRecent.setVisibility(View.VISIBLE);
            cardTeam.setVisibility(View.GONE);
        }

        // stats
        String[] month = TimeUtils.monthRange(0);
        List<Attendance> monthList = db.getAttendanceRange(user.id, month[0], month[1]);
        long lateTotal = 0;
        for (Attendance a : monthList) lateTotal += TimeUtils.lateMinutes(a.checkIn, user.shiftStart);
        UiUtils.renderStats(requireContext(), statsContainer,
                new UiUtils.StatItem(R.drawable.ic_timer,
                        today == null ? "--" : TimeUtils.formatTime(today.checkIn), "Latest Check-in"),
                new UiUtils.StatItem(R.drawable.ic_calendar,
                        String.valueOf(monthList.size()), "Working Days (month)"),
                new UiUtils.StatItem(R.drawable.ic_check,
                        String.valueOf(db.countSubmitted(user.id)), "Reports Submitted"),
                new UiUtils.StatItem(R.drawable.ic_clock,
                        lateTotal + " min", "Late Minutes (month)"));

        // recent timesheet
        List<Attendance> recent = db.getRecentAttendance(user.id, 5);
        rvRecent.setAdapter(new AttendanceAdapter(recent, user.shiftStart));
        tvEmptyRecent.setVisibility(recent.isEmpty() ? View.VISIBLE : View.GONE);

        updateButtons();
        updateTimer();
    }

    private void updateButtons() {
        boolean notStarted = today == null;
        boolean open = today != null && today.isOpen();
        btnCheckIn.setEnabled(notStarted);
        btnBreak.setEnabled(open);
        btnCheckOut.setEnabled(open);
        btnBreak.setText(open && today.isOnBreak() ? "Resume Work" : "Take Break");
    }

    private void updateTimer() {
        if (!isAdded() || user == null || user.isAdmin()) return;
        long worked = today == null ? 0 : today.workedMs();
        long totalSec = worked / 1000;
        tvHours.setText(TimeUtils.two(totalSec / 3600));
        tvMins.setText(TimeUtils.two((totalSec % 3600) / 60));
        tvSecs.setText(TimeUtils.two(totalSec % 60));

        int pct = (int) Math.min(100, worked * 100 / TimeUtils.SHIFT_TARGET_MS);
        progressDay.setProgress(pct);
        tvProgress.setText(pct + "% of 8h");

        String status;
        int color;
        if (today == null) {
            status = "NOT STARTED";
            color = R.color.text_secondary;
        } else if (!today.isOpen()) {
            status = "COMPLETED";
            color = R.color.success;
        } else if (today.isOnBreak()) {
            status = "ON BREAK";
            color = R.color.warning;
        } else {
            status = "WORKING";
            color = R.color.primary;
        }
        tvStatus.setText(status);
        tvStatus.setTextColor(ContextCompat.getColor(requireContext(), color));
    }

    private void loadTeam() {
        teamContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (User e : db.getEmployees()) {
            Attendance a = db.getAttendance(e.id, TimeUtils.today());
            View row = inflater.inflate(R.layout.item_team_member, teamContainer, false);
            ((TextView) row.findViewById(R.id.tvInitials)).setText(e.initials());
            ((TextView) row.findViewById(R.id.tvName)).setText(e.name);
            ((TextView) row.findViewById(R.id.tvDept)).setText(e.department + " • " + e.shiftName);

            String state;
            int color;
            if (a == null) {
                state = "Absent";
                color = R.color.danger;
            } else if (!a.isOpen()) {
                state = "Completed";
                color = R.color.success;
            } else if (a.isOnBreak()) {
                state = "On break";
                color = R.color.warning;
            } else {
                state = "Working";
                color = R.color.primary;
            }
            TextView tvState = row.findViewById(R.id.tvState);
            tvState.setText(state);
            tvState.setTextColor(ContextCompat.getColor(requireContext(), color));
            ((TextView) row.findViewById(R.id.tvHours)).setText(
                    a == null ? "0h 0m" : TimeUtils.duration(a.workedMs()));
            teamContainer.addView(row);
        }
    }
}
