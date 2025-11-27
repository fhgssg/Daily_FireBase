package com.example.knowledgecheck;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.ToggleButton;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MealAdapter extends RecyclerView.Adapter<MealAdapter.MealViewHolder> {

    private Context context;
    private List<Meal> mealList;

    public MealAdapter(Context context, List<Meal> mealList) {
        this.context = context;
        this.mealList = mealList;
    }

    @NonNull
    @Override
    public MealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Sử dụng layout food_list.xml
        View view = LayoutInflater.from(context).inflate(R.layout.food_list, parent, false);
        return new MealViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MealViewHolder holder, int position) {
        Meal meal = mealList.get(position);
        holder.tvTime.setText(meal.getTime());
        holder.tvType.setText(meal.getMealType());
        holder.tvDetails.setText(meal.getDetails());

        // Set icon (đảm bảo meal.getIconRes() trả về int hợp lệ)
        if (meal.getIconRes() != 0) {
            holder.ivIcon.setImageResource(meal.getIconRes());
        }

        if (holder.btnAlarm != null) {
            holder.btnAlarm.setChecked(meal.isAlarmOn());
            // Đổi icon khi check/uncheck
            holder.btnAlarm.setBackgroundResource(meal.isAlarmOn() ? R.drawable.alarm_on_icon : R.drawable.alarm_off_icon);
        }
    }

    @Override
    public int getItemCount() {
        return mealList.size();
    }

    public static class MealViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime, tvType, tvDetails;
        ImageView ivIcon;
        ToggleButton btnAlarm;

        public MealViewHolder(@NonNull View itemView) {
            super(itemView);
            // Tìm ID khớp với food_list.xml
            tvTime = itemView.findViewById(R.id.tvMealTime);
            tvType = itemView.findViewById(R.id.tvMealType);
            tvDetails = itemView.findViewById(R.id.tvMealDetails);
            ivIcon = itemView.findViewById(R.id.ivMealIcon);
            btnAlarm = itemView.findViewById(R.id.btnAlarm);
        }
    }
}