package com.tekxai.tracker.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tekxai.tracker.R;
import com.tekxai.tracker.model.HrDocument;

import java.util.List;

public class DocumentAdapter extends RecyclerView.Adapter<DocumentAdapter.VH> {

    public interface OnDocumentClick {
        void onClick(HrDocument doc);
    }

    private final List<HrDocument> items;
    private final OnDocumentClick listener;

    public DocumentAdapter(List<HrDocument> items, OnDocumentClick listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_document, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        HrDocument d = items.get(position);
        h.title.setText(d.title);
        h.category.setText(d.category);
        h.itemView.setOnClickListener(v -> listener.onClick(d));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class VH extends RecyclerView.ViewHolder {
        final TextView title, category;

        VH(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.tvTitle);
            category = v.findViewById(R.id.tvCategory);
        }
    }
}
