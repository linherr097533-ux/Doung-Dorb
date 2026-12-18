package com.example.my_project;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.VH> {

    public interface OnChange { void onChanged(); }
    public interface OnStudentClick { void onStudentClick(StudentItem student); }

    private final List<StudentItem> items;
    private final OnChange listener;
    private final OnStudentClick studentClickListener;

    public StudentAdapter(List<StudentItem> items, OnChange listener) {
        this(items, listener, null);
    }

    public StudentAdapter(List<StudentItem> items, OnChange listener, OnStudentClick studentClickListener) {
        this.items = items;
        this.listener = listener;
        this.studentClickListener = studentClickListener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        StudentItem s = items.get(position);
        h.tvInitials.setText(s.getInitials());
        h.tvName.setText(s.name);
        if (s.studentId != null && !s.studentId.isEmpty()) {
            h.tvNote.setVisibility(View.VISIBLE);
            h.tvNote.setText(s.studentId);
        } else {
            h.tvNote.setVisibility(View.GONE);
        }

        paint(h.btnP, s.status == StudentItem.PRESENT, "#1B6B3A");
        paint(h.btnL, s.status == StudentItem.LATE, "#A04A00");
        paint(h.btnA, s.status == StudentItem.ABSENT, "#C62828");
        paint(h.btnE, s.status == StudentItem.PERMISSION, "#1565C0");

        h.btnP.setOnClickListener(v -> setAtHolder(h, StudentItem.PRESENT));
        h.btnL.setOnClickListener(v -> setAtHolder(h, StudentItem.LATE));
        h.btnA.setOnClickListener(v -> setAtHolder(h, StudentItem.ABSENT));
        h.btnE.setOnClickListener(v -> setAtHolder(h, StudentItem.PERMISSION));
        h.itemView.setOnClickListener(v -> {
            if (studentClickListener == null) return;
            int pos = h.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && pos < items.size()) {
                studentClickListener.onStudentClick(items.get(pos));
            }
        });
    }

    private void setAtHolder(VH h, int status) {
        int pos = h.getBindingAdapterPosition();
        if (pos == RecyclerView.NO_POSITION || pos >= items.size()) {
            return;
        }
        set(items.get(pos), status, pos);
    }

    private void set(StudentItem s, int status, int position) {
        s.status = status;
        notifyItemChanged(position);
        listener.onChanged();
    }

    private void paint(TextView b, boolean active, String colorHex) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(b.getResources().getDisplayMetrics().density * 8);
        bg.setColor(Color.parseColor(active ? colorHex : "#EEF1F1"));
        b.setBackground(bg);
        b.setTextColor(active ? Color.WHITE : Color.parseColor("#444444"));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvInitials, tvName, tvNote, btnP, btnL, btnA, btnE;

        VH(View v) {
            super(v);
            tvInitials = v.findViewById(R.id.tvInitials);
            tvName = v.findViewById(R.id.tvName);
            tvNote = v.findViewById(R.id.tvNote);
            btnP = v.findViewById(R.id.btnP);
            btnL = v.findViewById(R.id.btnL);
            btnA = v.findViewById(R.id.btnA);
            btnE = v.findViewById(R.id.btnE);
        }
    }
}
