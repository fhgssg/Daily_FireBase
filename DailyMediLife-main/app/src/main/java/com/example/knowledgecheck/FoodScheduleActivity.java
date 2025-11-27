package com.example.knowledgecheck;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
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

public class FoodScheduleActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MealAdapter adapter;
    private List<Meal> mealList;
    private FirestoreHelper firestoreHelper;

    // Sửa: Dùng Button thường thay vì FloatingActionButton cho khớp với XML
    private Button btnAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_food_schedule);

        firestoreHelper = new FirestoreHelper();

        // --- SỬA ID CHO KHỚP VỚI FILE XML CỦA BẠN ---
        recyclerView = findViewById(R.id.mealRV);      // Cũ: recyclerViewFood -> Mới: mealRV
        btnAdd = findViewById(R.id.addMealBTN);        // Cũ: fabAddFood -> Mới: addMealBTN
        // ---------------------------------------------

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        mealList = new ArrayList<>();

        adapter = new MealAdapter(this, mealList);
        recyclerView.setAdapter(adapter);

        loadMeals();

        // Sự kiện bấm nút thêm
        btnAdd.setOnClickListener(v -> showAddMealDialog());

        // Xử lý giao diện đè lên nhau (Edge to edge)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void loadMeals() {
        firestoreHelper.getAllMeals(new FirestoreHelper.OnMealsLoaded() {
            @Override
            public void onLoaded(List<Meal> list) {
                mealList.clear();
                mealList.addAll(list);
                adapter.notifyDataSetChanged();
            }
        });
    }

    private void showAddMealDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_meal, null);
        builder.setView(dialogView);

        Spinner spinnerMealType = dialogView.findViewById(R.id.spinnerMealType);
        EditText etMealTime = dialogView.findViewById(R.id.etMealTime);
        Button btnTimePicker = dialogView.findViewById(R.id.btnTimePicker);
        EditText etMealDetails = dialogView.findViewById(R.id.etMealDetails);
        CheckBox cbHasAlarm = dialogView.findViewById(R.id.cbHasAlarm);
        Button btnSaveMeal = dialogView.findViewById(R.id.btnSaveMeal);

        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(this,
                R.array.meal_types, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMealType.setAdapter(spinnerAdapter);

        AlertDialog dialog = builder.create();

        btnTimePicker.setOnClickListener(v -> showTimePicker(etMealTime));

        btnSaveMeal.setOnClickListener(v -> {
            saveMeal(spinnerMealType, etMealTime, etMealDetails, cbHasAlarm, dialog);
        });

        dialog.show();
    }

    private void showTimePicker(EditText timeEditText) {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, selectedHour, selectedMinute) -> {
                    String amPm = (selectedHour < 12) ? "AM" : "PM";
                    int hour12 = (selectedHour > 12) ? selectedHour - 12 : selectedHour;
                    if (hour12 == 0) hour12 = 12;

                    String formattedTime = String.format(Locale.getDefault(),
                            "%02d:%02d %s", hour12, selectedMinute, amPm);
                    timeEditText.setText(formattedTime);
                }, hour, minute, false);
        timePickerDialog.show();
    }

    private void saveMeal(Spinner spinner, EditText etTime, EditText etDetails, CheckBox cbAlarm, AlertDialog dialog) {
        String type = spinner.getSelectedItem().toString();
        String time = etTime.getText().toString().trim();
        String details = etDetails.getText().toString().trim();
        boolean alarm = cbAlarm.isChecked();

        if (time.isEmpty() || details.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int iconId = getMealIcon(type);

        Meal newMeal = new Meal(type, time, details, alarm, iconId);

        Toast.makeText(this, "Saving to Cloud...", Toast.LENGTH_SHORT).show();
        firestoreHelper.addMeal(newMeal, new FirestoreHelper.OnTaskComplete() {
            @Override
            public void onSuccess() {
                Toast.makeText(FoodScheduleActivity.this, "Saved successfully!", Toast.LENGTH_SHORT).show();
                loadMeals();
                dialog.dismiss();
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(FoodScheduleActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private int getMealIcon(String mealType) {
        switch (mealType.toLowerCase()) {
            case "breakfast": return R.drawable.breakfast_icon;
            case "lunch": return R.drawable.lunch_icon;
            case "dinner": return R.drawable.dinner_icon;
            case "snack": return R.drawable.snack_icon;
            default: return R.drawable.meal_icon;
        }
    }
}