package com.tekxai.tracker.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.tekxai.tracker.R;
import com.tekxai.tracker.model.Attendance;
import com.tekxai.tracker.util.TimeUtils;

import java.util.List;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.VH> {

    private final List<Attendance> items;
    private final String shiftStart;

    public AttendanceAdapter(List<Attendance> items, String shiftStart) {
        this.items = items;
        this.shiftStart = shiftStart;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attendance, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Attendance a = items.get(position);
        h.date.setText(TimeUtils.formatDay(a.date));
        String out = a.isOpen() ? "Working" : TimeUtils.formatTime(a.checkOut);
        h.times.setText("In " + TimeUtils.formatTime(a.checkIn) + "  •  Out " + out);
        h.total.setText(TimeUtils.duration(a.workedMs()));

        long late = TimeUtils.lateMinutes(a.checkIn, shiftStart);
        int colorRes;
        String text;
        if (a.isOpen()) {
            text = a.isOnBreak() ? "On break" : "In progress";
            colorRes = R.color.primary;
        } else if (late > 0) {
            text = "Late " + late + "m";
            colorRes = R.color.warning;
        } else {
            text = "On time";
            colorRes = R.color.success;
        }
        h.status.setText(text);
        h.status.setTextColor(ContextCompat.getColor(h.itemView.getContext(), colorRes));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class VH extends RecyclerView.ViewHolder {
        final TextView date, times, total, status;

        VH(@NonNull View v) {
            super(v);
            date = v.findViewById(R.id.tvDate);
            times = v.findViewById(R.id.tvTimes);
            total = v.findViewById(R.id.tvTotal);
            status = v.findViewById(R.id.tvStatus);
        }
    }
}
