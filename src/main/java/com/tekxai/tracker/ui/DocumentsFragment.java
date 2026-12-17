package com.tekxai.tracker.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.tekxai.tracker.R;
import com.tekxai.tracker.db.DatabaseHelper;

public class DocumentsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_documents, container, false);
        RecyclerView rv = v.findViewById(R.id.rvDocs);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(new DocumentAdapter(
                DatabaseHelper.getInstance(requireContext()).getDocuments(),
                doc -> new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(doc.title)
                        .setMessage(doc.content)
                        .setPositiveButton("Close", null)
                        .show()));
        return v;
    }
}
