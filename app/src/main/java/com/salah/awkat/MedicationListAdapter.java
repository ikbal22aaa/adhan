package com.salah.awkat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MedicationListAdapter extends RecyclerView.Adapter<MedicationListAdapter.ViewHolder> {

    private List<ManualMedication> medications;
    private OnDeleteClickListener deleteListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(int position);
    }

    public MedicationListAdapter(List<ManualMedication> medications, OnDeleteClickListener deleteListener) {
        this.medications = medications;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_medication, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ManualMedication med = medications.get(position);
        holder.tvName.setText(med.getName());
        
        String prayerName = PrayerCalculator.PRAYER_NAMES[med.getPrayerIndex()];
        String timeDesc;
        int offset = med.getOffsetMinutes();
        
        if (offset == 0) {
            timeDesc = "في وقت صلاة " + prayerName;
        } else if (offset < 0) {
            timeDesc = Math.abs(offset) + " دقيقة قبل صلاة " + prayerName;
        } else {
            timeDesc = offset + " دقيقة بعد صلاة " + prayerName;
        }
        
        holder.tvTime.setText(timeDesc);
        holder.btnDelete.setOnClickListener(v -> deleteListener.onDeleteClick(position));
    }

    @Override
    public int getItemCount() {
        return medications.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvTime;
        ImageButton btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvMedName);
            tvTime = itemView.findViewById(R.id.tvMedTime);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
