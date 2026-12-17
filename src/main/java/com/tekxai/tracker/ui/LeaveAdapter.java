package com.tekxai.tracker.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.tekxai.tracker.R;
import com.tekxai.tracker.model.Leave;
import com.tekxai.tracker.util.TimeUtils;

import java.util.List;

public class LeaveAdapter extends RecyclerView.Adapter<LeaveAdapter.VH> {

    public interface OnDecision {
        void onDecision(Leave leave, boolean approve);
    }

    private final List<Leave> items;
    private final boolean adminMode;
    private final OnDecision listener;

    public LeaveAdapter(List<Leave> items, boolean adminMode, OnDecision listener) {
        this.items = items;
        this.adminMode = adminMode;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_leave, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Leave l = items.get(position);
        h.title.setText(adminMode ? l.userName + " • " + l.type : l.type);
        long days = l.days();
        h.dates.setText(TimeUtils.formatDay(l.startDate) + " – " + TimeUtils.formatDay(l.endDate)
                + "  (" + days + (days == 1 ? " day)" : " days)"));
        h.reason.setText(l.reason);

        int color;
        if (Leave.APPROVED.equals(l.status)) color = R.color.success;
        else if (Leave.REJECTED.equals(l.status)) color = R.color.danger;
        else color = R.color.warning;
        h.status.setText(l.status);
        h.status.setTextColor(ContextCompat.getColor(h.itemView.getContext(), color));

        boolean showActions = adminMode && Leave.PENDING.equals(l.status);
        h.actions.setVisibility(showActions ? View.VISIBLE : View.GONE);
        h.approve.setOnClickListener(v -> listener.onDecision(l, true));
        h.reject.setOnClickListener(v -> listener.onDecision(l, false));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class VH extends RecyclerView.ViewHolder {
        final TextView title, dates, reason, status;
        final View actions, approve, reject;

        VH(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.tvTitle);
            dates = v.findViewById(R.id.tvDates);
            reason = v.findViewById(R.id.tvReason);
            status = v.findViewById(R.id.tvStatus);
            actions = v.findViewById(R.id.actions);
            approve = v.findViewById(R.id.btnApprove);
            reject = v.findViewById(R.id.btnReject);
        }
    }
}
