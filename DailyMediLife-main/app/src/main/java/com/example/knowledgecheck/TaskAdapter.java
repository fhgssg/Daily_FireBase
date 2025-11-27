package com.example.knowledgecheck;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private Context context;
    private List<Task> taskList;

    // Constructor chuẩn: Context trước, List sau
    public TaskAdapter(Context context, List<Task> taskList) {
        this.context = context;
        this.taskList = taskList;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Đảm bảo tên file layout đúng
        View view = LayoutInflater.from(context).inflate(R.layout.task_item, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);

        // Dùng các getter mới trong Task.java
        holder.tvTaskName.setText(task.getTaskName()); // Cũ là getTitle()
        holder.tvTime.setText(task.getTime());         // Cũ là getDueTime()
        holder.tvDetails.setText(task.getDetails());   // Cũ là getDescription()

        if (holder.cbCompleted != null) {
            holder.cbCompleted.setChecked(task.isCompleted());
        }
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTaskName, tvTime, tvDetails;
        CheckBox cbCompleted;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            // Ánh xạ ID (Kiểm tra file layout_task_item.xml)
            try {
                // Các ID này thường là chuẩn, nếu sai hãy mở XML ra xem
                tvTaskName = itemView.findViewById(R.id.tvTaskTitle);
                tvTime = itemView.findViewById(R.id.tvDueTime);
                tvDetails = itemView.findViewById(R.id.tvTaskDescription);
                cbCompleted = itemView.findViewById(R.id.cbTaskCompleted);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}