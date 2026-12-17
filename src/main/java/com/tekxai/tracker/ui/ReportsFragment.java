package com.tekxai.tracker.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tekxai.tracker.R;
import com.tekxai.tracker.db.DatabaseHelper;
import com.tekxai.tracker.model.Attendance;
import com.tekxai.tracker.model.Report;
import com.tekxai.tracker.model.User;
import com.tekxai.tracker.util.Constants;
import com.tekxai.tracker.util.SessionManager;
import com.tekxai.tracker.util.TimeUtils;
import com.tekxai.tracker.util.UiUtils;

import java.util.ArrayList;
import java.util.List;

public class ReportsFragment extends Fragment {

    private DatabaseHelper db;
    private User user;
    private MaterialButton btnAction;
    private LinearLayout statsContainer;
    private RecyclerView rvReports;
    private TextView tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_reports, container, false);
        db = DatabaseHelper.getInstance(requireContext());
        user = db.getUser(new SessionManager(requireContext()).getUserId());

        btnAction = v.findViewById(R.id.btnAction);
        statsContainer = v.findViewById(R.id.statsContainer);
        rvReports = v.findViewById(R.id.rvReports);
        tvEmpty = v.findViewById(R.id.tvEmpty);
        rvReports.setLayoutManager(new LinearLayoutManager(requireContext()));
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        if (!isAdded() || user == null) return;
        String today = TimeUtils.today();
        Report todayReport = db.getReport(user.id, today);
        Attendance att = db.getAttendance(user.id, today);

        boolean agendaDone = todayReport != null;
        boolean reportDone = todayReport != null && todayReport.isSubmitted();

        if (!agendaDone) {
            btnAction.setText("Submit Today's Agenda");
            btnAction.setEnabled(true);
            btnAction.setOnClickListener(v -> showDialog(false));
        } else if (!reportDone) {
            btnAction.setText("Submit Daily Report");
            btnAction.setEnabled(true);
            btnAction.setOnClickListener(v -> showDialog(true));
        } else {
            btnAction.setText("Today's Report Submitted");
            btnAction.setEnabled(false);
        }

        List<Report> history = db.getReports(user.id);
        UiUtils.renderStats(requireContext(), statsContainer,
                new UiUtils.StatItem(R.drawable.ic_report, agendaDone ? "Submitted" : "Pending",
                        "Today's Agenda"),
                new UiUtils.StatItem(R.drawable.ic_document, reportDone ? "Done" : "Pending",
                        "Daily Report"),
                new UiUtils.StatItem(R.drawable.ic_clock,
                        att == null ? "0h 0m" : TimeUtils.duration(att.workedMs()), "Hours Today"),
                new UiUtils.StatItem(R.drawable.ic_check, String.valueOf(db.countSubmitted(user.id)),
                        "Reports History"));

        rvReports.setAdapter(new ReportAdapter(history));
        tvEmpty.setVisibility(history.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showDialog(boolean isReport) {
        View v = getLayoutInflater().inflate(R.layout.dialog_report, null);
        TextInputLayout til = v.findViewById(R.id.til);
        TextInputEditText et = v.findViewById(R.id.etText);
        TextView label = v.findViewById(R.id.tvActLabel);
        LinearLayout box = v.findViewById(R.id.activityContainer);
        List<CheckBox> checks = new ArrayList<>();

        if (isReport) {
            til.setHint("Work summary");
            for (String act : Constants.SALES_ACTIVITIES) {
                CheckBox cb = new CheckBox(requireContext());
                cb.setText(act);
                box.addView(cb);
                checks.add(cb);
            }
        } else {
            til.setHint("Today's agenda / plan");
            label.setVisibility(View.GONE);
            box.setVisibility(View.GONE);
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(isReport ? "Submit Daily Report" : "Submit Today's Agenda")
                .setView(v)
                .setPositiveButton("Submit", null)
                .setNegativeButton("Cancel", null)
                .create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x -> {
            String text = String.valueOf(et.getText()).trim();
            if (text.isEmpty()) {
                til.setError("This field is required");
                return;
            }
            String today = TimeUtils.today();
            if (isReport) {
                StringBuilder acts = new StringBuilder();
                for (CheckBox cb : checks) {
                    if (cb.isChecked()) {
                        if (acts.length() > 0) acts.append(",");
                        acts.append(cb.getText());
                    }
                }
                Attendance att = db.getAttendance(user.id, today);
                db.submitReport(user.id, today, text, acts.toString(), att == null ? 0 : att.workedMs());
                Toast.makeText(requireContext(), "Daily report submitted", Toast.LENGTH_SHORT).show();
            } else {
                db.saveAgenda(user.id, today, text);
                Toast.makeText(requireContext(), "Agenda submitted", Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
            load();
        });
    }
}
