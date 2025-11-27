package com.example.knowledgecheck;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class TasksActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TaskAdapter adapter;
    private List<Task> taskList;
    private FirestoreHelper firestoreHelper;
    private Button btnAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tasks);

        firestoreHelper = new FirestoreHelper();

        recyclerView = findViewById(R.id.tasksRecyclerView);
        btnAdd = findViewById(R.id.btnAddTask);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        taskList = new ArrayList<>();
        adapter = new TaskAdapter(this, taskList);
        recyclerView.setAdapter(adapter);

        loadTasks();

        btnAdd.setOnClickListener(v -> showAddTaskDialog());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void loadTasks() {
        firestoreHelper.getAllTasks(new FirestoreHelper.OnTasksLoaded() {
            @Override
            public void onLoaded(List<Task> list) {
                taskList.clear();
                taskList.addAll(list);
                adapter.notifyDataSetChanged();
            }
        });
    }

    private void showAddTaskDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_task, null);
        builder.setView(dialogView);

        // Các ID này giờ đã khớp với file XML mới
        EditText etName = dialogView.findViewById(R.id.etTaskName);
        EditText etTime = dialogView.findViewById(R.id.etTaskTime);
        EditText etDetails = dialogView.findViewById(R.id.etTaskDetails);
        Button btnTimePicker = dialogView.findViewById(R.id.btnTimePicker);
        Button btnSave = dialogView.findViewById(R.id.btnSaveTask);

        AlertDialog dialog = builder.create();

        btnTimePicker.setOnClickListener(v -> showTimePicker(etTime));

        btnSave.setOnClickListener(v -> {
            saveTask(etName, etTime, etDetails, dialog);
        });

        dialog.show();
    }

    private void showTimePicker(EditText timeEditText) {
        Calendar calendar = Calendar.getInstance();
        new TimePickerDialog(this, (view, hour, minute) -> {
            String amPm = (hour < 12) ? "AM" : "PM";
            int h = (hour > 12) ? hour - 12 : (hour == 0 ? 12 : hour);
            timeEditText.setText(String.format(Locale.getDefault(), "%02d:%02d %s", h, minute, amPm));
        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false).show();
    }

    private void saveTask(EditText etName, EditText etTime, EditText etDetails, AlertDialog dialog) {
        String name = etName.getText().toString().trim();
        String time = etTime.getText().toString().trim();
        String details = etDetails.getText().toString().trim();

        if (name.isEmpty() || time.isEmpty()) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Task newTask = new Task(name, time, details);

        firestoreHelper.addTask(newTask, new FirestoreHelper.OnTaskComplete() {
            @Override
            public void onSuccess() {
                Toast.makeText(TasksActivity.this, "Task added!", Toast.LENGTH_SHORT).show();
                loadTasks();
                dialog.dismiss();
            }
            @Override
            public void onFailure(String error) {
                Toast.makeText(TasksActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}