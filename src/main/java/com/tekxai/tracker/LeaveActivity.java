package com.tekxai.tracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tekxai.tracker.db.DatabaseHelper;
import com.tekxai.tracker.model.Leave;
import com.tekxai.tracker.model.User;
import com.tekxai.tracker.ui.LeaveAdapter;
import com.tekxai.tracker.util.SessionManager;
import com.tekxai.tracker.util.TimeUtils;

import java.util.List;
import java.util.Locale;

/** Employees apply for leave; the admin approves or rejects requests. */
public class LeaveActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private User user;
    private RecyclerView rv;
    private TextView tvEmpty;

    public interface DateCallback {
        void onDatePicked(String date);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leave);
        db = DatabaseHelper.getInstance(this);
        user = db.getUser(new SessionManager(this).getUserId());
        if (user == null) {
            finish();
            return;
        }

        rv = findViewById(R.id.rvLeaves);
        tvEmpty = findViewById(R.id.tvEmpty);
        rv.setLayoutManager(new LinearLayoutManager(this));
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        MaterialButton btnApply = findViewById(R.id.btnApply);
        if (user.isAdmin()) {
            btnApply.setVisibility(View.GONE);
            ((TextView) findViewById(R.id.tvTitle)).setText("Leave Approvals");
        } else {
            btnApply.setOnClickListener(v -> showApplyDialog());
        }
        load();
    }

    private void load() {
        List<Leave> list = user.isAdmin() ? db.getAllLeaves() : db.getLeaves(user.id);
        rv.setAdapter(new LeaveAdapter(list, user.isAdmin(), (leave, approve) -> {
            db.updateLeaveStatus(leave.id, approve ? Leave.APPROVED : Leave.REJECTED);
            Toast.makeText(this, approve ? "Leave approved" : "Leave rejected", Toast.LENGTH_SHORT).show();
            load();
        }));
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showApplyDialog() {
        View v = getLayoutInflater().inflate(R.layout.dialog_leave, null);
        Spinner spType = v.findViewById(R.id.spType);
        MaterialButton btnFrom = v.findViewById(R.id.btnFrom);
        MaterialButton btnTo = v.findViewById(R.id.btnTo);
        TextInputLayout tilReason = v.findViewById(R.id.tilReason);
        TextInputEditText etReason = v.findViewById(R.id.etReason);

        String[] types = {"Sick Leave", "Casual Leave", "Annual Leave"};
        spType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types));

        final String[] from = {TimeUtils.today()};
        final String[] to = {TimeUtils.today()};
        btnFrom.setText("From: " + TimeUtils.formatLongDay(from[0]));
        btnTo.setText("To: " + TimeUtils.formatLongDay(to[0]));
        btnFrom.setOnClickListener(x -> pickDate(from[0], d -> {
            from[0] = d;
            btnFrom.setText("From: " + TimeUtils.formatLongDay(d));
        }));
        btnTo.setOnClickListener(x -> pickDate(to[0], d -> {
            to[0] = d;
            btnTo.setText("To: " + TimeUtils.formatLongDay(d));
        }));

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Apply for Leave")
                .setView(v)
                .setPositiveButton("Submit", null)
                .setNegativeButton("Cancel", null)
                .create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x -> {
            String reason = String.valueOf(etReason.getText()).trim();
            if (reason.isEmpty()) {
                tilReason.setError("Please enter a reason");
                return;
            }
            if (to[0].compareTo(from[0]) < 0) {
                Toast.makeText(this, "End date cannot be before start date", Toast.LENGTH_SHORT).show();
                return;
            }
            db.addLeave(user.id, from[0], to[0], types[spType.getSelectedItemPosition()], reason);
            Toast.makeText(this, "Leave request submitted", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
            load();
        });
    }

    private void pickDate(String current, DateCallback callback) {
        String[] p = current.split("-");
        new DatePickerDialog(this,
                (view, y, m, d) -> callback.onDatePicked(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)),
                Integer.parseInt(p[0]), Integer.parseInt(p[1]) - 1, Integer.parseInt(p[2])).show();
    }
}
