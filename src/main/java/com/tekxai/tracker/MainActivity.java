package com.tekxai.tracker;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.tekxai.tracker.db.DatabaseHelper;
import com.tekxai.tracker.model.User;
import com.tekxai.tracker.ui.DashboardFragment;
import com.tekxai.tracker.ui.DocumentsFragment;
import com.tekxai.tracker.ui.ProfileFragment;
import com.tekxai.tracker.ui.ReportsFragment;
import com.tekxai.tracker.ui.TimesheetFragment;
import com.tekxai.tracker.util.NotificationHelper;
import com.tekxai.tracker.util.ReminderScheduler;
import com.tekxai.tracker.util.SessionManager;

public class MainActivity extends AppCompatActivity {

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> { });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SessionManager session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_main);

        setupReminders(session);

        BottomNavigationView nav = findViewById(R.id.bottom_nav);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment f;
            if (id == R.id.nav_dashboard) f = new DashboardFragment();
            else if (id == R.id.nav_timesheet) f = new TimesheetFragment();
            else if (id == R.id.nav_reports) f = new ReportsFragment();
            else if (id == R.id.nav_documents) f = new DocumentsFragment();
            else f = new ProfileFragment();
            show(f);
            return true;
        });

        if (savedInstanceState == null) {
            nav.setSelectedItemId(R.id.nav_dashboard);
        }
    }

    private void setupReminders(SessionManager session) {
        NotificationHelper.createChannel(this);
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
        User user = DatabaseHelper.getInstance(this).getUser(session.getUserId());
        if (user != null && session.isRemindersEnabled()) {
            ReminderScheduler.scheduleAll(this, user);
        }
    }

    private void show(@NonNull Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
