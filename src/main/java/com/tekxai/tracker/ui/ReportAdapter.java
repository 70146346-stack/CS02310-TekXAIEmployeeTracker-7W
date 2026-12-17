package com.tekxai.tracker.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.tekxai.tracker.R;
import com.tekxai.tracker.model.Report;
import com.tekxai.tracker.util.TimeUtils;

import java.util.List;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.VH> {

    private final List<Report> items;

    public ReportAdapter(List<Report> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_report, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Report r = items.get(position);
        h.date.setText(TimeUtils.formatDay(r.date));
        h.hours.setText(r.isSubmitted() ? TimeUtils.duration(r.hoursMs) : "Report pending");

        String agenda = (r.agenda == null || r.agenda.isEmpty()) ? "" : "Agenda: " + r.agenda;
        String notes = (r.notes == null) ? "" : r.notes;
        String text = notes.isEmpty() ? agenda : (agenda.isEmpty() ? notes : agenda + "\n" + notes);
        h.notes.setText(text);

        h.chips.removeAllViews();
        if (r.activities != null && !r.activities.isEmpty()) {
            for (String act : r.activities.split(",")) {
                Chip chip = new Chip(h.itemView.getContext());
                chip.setText(act.trim());
                chip.setClickable(false);
                chip.setCheckable(false);
                chip.setChipBackgroundColorResource(R.color.chip_bg);
                chip.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.chip_text));
                chip.setTextSize(11f);
                h.chips.addView(chip);
            }
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class VH extends RecyclerView.ViewHolder {
        final TextView date, hours, notes;
        final ChipGroup chips;

        VH(@NonNull View v) {
            super(v);
            date = v.findViewById(R.id.tvDate);
            hours = v.findViewById(R.id.tvHours);
            notes = v.findViewById(R.id.tvNotes);
            chips = v.findViewById(R.id.chipActivities);
        }
    }
}
