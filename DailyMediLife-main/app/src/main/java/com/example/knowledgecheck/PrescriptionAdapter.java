package com.example.knowledgecheck;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class PrescriptionAdapter extends RecyclerView.Adapter<PrescriptionAdapter.PrescriptionViewHolder> {

    private Context context;
    private List<Prescription> prescriptionList;

    public PrescriptionAdapter(Context context, List<Prescription> prescriptionList) {
        this.context = context;
        this.prescriptionList = prescriptionList;
    }

    @NonNull
    @Override
    public PrescriptionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Dùng prescription_list.xml vừa tạo
        View view = LayoutInflater.from(context).inflate(R.layout.prescription_list, parent, false);
        return new PrescriptionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PrescriptionViewHolder holder, int position) {
        Prescription p = prescriptionList.get(position);
        holder.tvName.setText(p.getMedicationType()); // Hoặc p.getDetails() tùy logic
        holder.tvTime.setText(p.getTime());
        if (p.getIconRes() != 0) {
            holder.ivIcon.setImageResource(p.getIconRes());
        }
    }

    @Override
    public int getItemCount() { return prescriptionList.size(); }

    public static class PrescriptionViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvTime;
        ImageView ivIcon;

        public PrescriptionViewHolder(@NonNull View itemView) {
            super(itemView);
            // ID khớp với prescription_list.xml
            tvName = itemView.findViewById(R.id.tvMedicationName);
            tvTime = itemView.findViewById(R.id.tvMedicationTime);
            ivIcon = itemView.findViewById(R.id.ivMedicationIcon);
        }
    }
}