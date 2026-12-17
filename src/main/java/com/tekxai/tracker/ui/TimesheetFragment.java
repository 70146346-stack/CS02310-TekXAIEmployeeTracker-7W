package com.tekxai.tracker.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.tekxai.tracker.R;
import com.tekxai.tracker.db.DatabaseHelper;
import com.tekxai.tracker.model.Attendance;
import com.tekxai.tracker.model.User;
import com.tekxai.tracker.util.SessionManager;
import com.tekxai.tracker.util.PdfReportGenerator;
import com.tekxai.tracker.util.TimeUtils;
import com.tekxai.tracker.util.UiUtils;

import java.io.File;
import java.util.List;

public class TimesheetFragment extends Fragment {

    private static final int MODE_WEEK = 0;
    private static final int MODE_MONTH = 1;

    private DatabaseHelper db;
    private User user;
    private int mode = MODE_WEEK;
    private int offset = 0;

    private LinearLayout monthStats, periodStats;
    private TextView tvPeriod, tvPeriodTotal, tvEmpty;
    private RecyclerView rvTimesheet;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_timesheet, container, false);
        db = DatabaseHelper.getInstance(requireContext());
        user = db.getUser(new SessionManager(requireContext()).getUserId());

        monthStats = v.findViewById(R.id.monthStats);
        periodStats = v.findViewById(R.id.periodStats);
        tvPeriod = v.findViewById(R.id.tvPeriod);
        tvPeriodTotal = v.findViewById(R.id.tvPeriodTotal);
        tvEmpty = v.findViewById(R.id.tvEmpty);
        rvTimesheet = v.findViewById(R.id.rvTimesheet);
        rvTimesheet.setLayoutManager(new LinearLayoutManager(requireContext()));

        MaterialButtonToggleGroup toggle = v.findViewById(R.id.toggleMode);
        toggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            mode = (checkedId == R.id.btnWeekly) ? MODE_WEEK : MODE_MONTH;
            offset = 0;
            refresh();
        });
        v.findViewById(R.id.btnExport).setOnClickListener(x -> exportPdf());
        v.findViewById(R.id.btnPrev).setOnClickListener(x -> {
            offset--;
            refresh();
        });
        v.findViewById(R.id.btnNext).setOnClickListener(x -> {
            if (offset < 0) {
                offset++;
                refresh();
            }
        });
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    /** Builds the monthly PDF (selected month in monthly mode, otherwise this month) and opens the share sheet. */
    private void exportPdf() {
        if (user == null) return;
        String[] r = TimeUtils.monthRange(mode == MODE_MONTH ? offset : 0);
        try {
            File file = PdfReportGenerator.generate(requireContext(), user, r[0], r[1]);
            Uri uri = FileProvider.getUriForFile(requireContext(),
                    requireContext().getPackageName() + ".fileprovider", file);
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("application/pdf");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.putExtra(Intent.EXTRA_SUBJECT, "Monthly attendance report - " + TimeUtils.formatMonth(r[0]));
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(send, "Share or save report"));
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Could not create PDF: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void refresh() {
        if (!isAdded() || user == null) return;

        // ---- this month summary (shift + late stats)
        String[] m = TimeUtils.monthRange(0);
        List<Attendance> monthList = db.getAttendanceRange(user.id, m[0], m[1]);
        long lateCount = 0, lateMinutes = 0;
        for (Attendance a : monthList) {
            long late = TimeUtils.lateMinutes(a.checkIn, user.shiftStart);
            if (late > 0) {
                lateCount++;
                lateMinutes += late;
            }
        }
        UiUtils.renderStats(requireContext(), monthStats,
                new UiUtils.StatItem(R.drawable.ic_work, user.shiftName,
                        "My Shift " + user.shiftStart + "–" + user.shiftEnd),
                new UiUtils.StatItem(R.drawable.ic_calendar, String.valueOf(monthList.size()),
                        "Working Days (month)"),
                new UiUtils.StatItem(R.drawable.ic_clock, String.valueOf(lateCount), "Late Count (month)"),
                new UiUtils.StatItem(R.drawable.ic_timer, String.valueOf(lateMinutes), "Late Minutes (month)"));

        // ---- selected period
        String[] r = (mode == MODE_WEEK) ? TimeUtils.weekRange(offset) : TimeUtils.monthRange(offset);
        tvPeriod.setText(mode == MODE_WEEK
                ? TimeUtils.formatLongDay(r[0]) + " – " + TimeUtils.formatLongDay(r[1])
                : TimeUtils.formatMonth(r[0]));

        List<Attendance> list = db.getAttendanceRange(user.id, r[0], r[1]);
        long total = 0, brk = 0, idle = 0, productive = 0;
        for (Attendance a : list) {
            total += a.workedMs();
            brk += a.totalBreakMs();
            idle += a.idleMs;
            productive += a.productiveMs();
        }
        tvPeriodTotal.setText("Total: " + TimeUtils.duration(total));
        UiUtils.renderStats(requireContext(), periodStats,
                new UiUtils.StatItem(R.drawable.ic_clock, TimeUtils.duration(total), "Total Duration"),
                new UiUtils.StatItem(R.drawable.ic_timer, TimeUtils.duration(brk), "Total Break Time"),
                new UiUtils.StatItem(R.drawable.ic_calendar, TimeUtils.duration(idle), "Total Idle Time"),
                new UiUtils.StatItem(R.drawable.ic_bar, TimeUtils.duration(productive), "Productive Hours"));

        rvTimesheet.setAdapter(new AttendanceAdapter(list, user.shiftStart));
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
