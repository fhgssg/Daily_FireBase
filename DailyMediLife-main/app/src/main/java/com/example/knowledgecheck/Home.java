package com.example.knowledgecheck;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class Home extends AppCompatActivity {
    private final FirebaseAuth mAuth = FirebaseAuth.getInstance();

    // Views
    private CardView bmiCV, waterIntakeCV, funCV, cardHealthTips;
    private TextView tvDate, seeAllFoodTV, seeAllTaskTV, seeAllPrescriptions, tvBmiValue, tvWaterValue;
    private TextView tvNextMeal, tvNextMed, tvMedCount, tvTipTitle, tvTipContent;
    private Button addPrescriptions, addFood;
    private ImageView ivProfile;

    // --- SỬA ĐỔI: Chỉ dùng FirestoreHelper, bỏ hết các DatabaseHelper cũ ---
    private FirestoreHelper firestoreHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        // Khởi tạo Firestore Helper
        firestoreHelper = new FirestoreHelper();

        // Xử lý giao diện
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setUserGreeting();
        setCurrentDate();

        // Tải dữ liệu từ Firebase
        loadLatestBMI();
        loadLatestBP();
        loadPrescriptionData();
        loadNextMeal();

        fetchHealthTip();
        setupClickListeners();
    }

    private void initViews() {
        tvDate = findViewById(R.id.tvDate);
        bmiCV = findViewById(R.id.cardBmi);
        waterIntakeCV = findViewById(R.id.cardWaterIntake); // Card này dùng để nhập Huyết áp
        seeAllFoodTV = findViewById(R.id.seeAllFoodTV);
        seeAllTaskTV = findViewById(R.id.seeAllTaskTV);
        funCV = findViewById(R.id.funCV);
        ivProfile = findViewById(R.id.ivProfile);
        seeAllPrescriptions = findViewById(R.id.tvSeeAllPrescriptions);
        addFood = findViewById(R.id.btnAddFood);
        addPrescriptions = findViewById(R.id.btnAddPrescription);
        tvBmiValue = findViewById(R.id.tvBmiValue);
        tvWaterValue = findViewById(R.id.tvWaterValue);
        tvNextMed = findViewById(R.id.tvNextMed);
        tvMedCount = findViewById(R.id.tvMedCount);
        tvNextMeal = findViewById(R.id.tvNextMeal);
        tvTipTitle = findViewById(R.id.tvTipTitle);
        tvTipContent = findViewById(R.id.tvTipContent);
        cardHealthTips = findViewById(R.id.cardHealthTips);
    }

    private void setupClickListeners() {
        bmiCV.setOnClickListener(v -> startActivity(new Intent(Home.this, BMICalculateActivity.class)));

        // Sửa: Nhấn vào Card nước (thực ra là Huyết áp) để nhập Huyết áp
        waterIntakeCV.setOnClickListener(v -> showBPInputDialog());

        seeAllFoodTV.setOnClickListener(v -> startActivity(new Intent(Home.this, FoodScheduleActivity.class)));
        seeAllPrescriptions.setOnClickListener(v -> startActivity(new Intent(Home.this, PrescriptionsScheaduleActivity.class)));
        seeAllTaskTV.setOnClickListener(v -> startActivity(new Intent(Home.this, TasksActivity.class)));
        funCV.setOnClickListener(v -> startActivity(new Intent(Home.this, TicTacToeActivity.class)));

        ivProfile.setOnClickListener(v -> showProfilePopupMenu(v));
        addPrescriptions.setOnClickListener(v -> showAddPrescriptionDialog());
        addFood.setOnClickListener(v -> showAddFoodDialog());
        cardHealthTips.setOnClickListener(v -> fetchHealthTip());
    }

    // --- 1. LOAD BMI TỪ FIREBASE ---
    private void loadLatestBMI() {
        firestoreHelper.getLatestBMIRecord(new FirestoreHelper.OnDataLoaded() {
            @Override
            public void onLoaded(float height, float weight, float bmi) {
                if (bmi > 0) {
                    String bmiStr = String.format(Locale.US, "%.1f", bmi);
                    tvBmiValue.setText(bmiStr);
                } else {
                    tvBmiValue.setText("N/A");
                }
            }
        });
    }

    // --- 2. LOAD HUYẾT ÁP TỪ FIREBASE ---
    private void loadLatestBP() {
        firestoreHelper.getLatestBPRecord(new FirestoreHelper.OnBPLoaded() {
            @Override
            public void onLoaded(int systolic, int diastolic) {
                if (systolic > 0) {
                    tvWaterValue.setText(systolic + "/" + diastolic);
                } else {
                    tvWaterValue.setText("N/A");
                }
            }
        });
    }

    // --- 3. LOAD THUỐC TỪ FIREBASE ---
    private void loadPrescriptionData() {
        firestoreHelper.getAllPrescriptions(new FirestoreHelper.OnPrescriptionsLoaded() {
            @Override
            public void onLoaded(List<Prescription> list) {
                if (list != null && !list.isEmpty()) {
                    // Lấy phần tử đầu tiên làm ví dụ (hoặc xử lý logic tìm thuốc tiếp theo)
                    Prescription nextMed = list.get(0);
                    tvNextMed.setText(nextMed.getMedicationType() + " - " + nextMed.getTime());
                    tvMedCount.setText(list.size() + " active prescriptions");
                } else {
                    tvNextMed.setText("No upcoming medications");
                    tvMedCount.setText("0 active prescriptions");
                }
            }
        });
    }

    // --- 4. LOAD BỮA ĂN TỪ FIREBASE ---
    private void loadNextMeal() {
        firestoreHelper.getAllMeals(new FirestoreHelper.OnMealsLoaded() {
            @Override
            public void onLoaded(List<Meal> list) {
                if (list != null && !list.isEmpty()) {
                    // Lấy bữa ăn đầu tiên
                    Meal nextMeal = list.get(0);
                    tvNextMeal.setText(nextMeal.getMealType() + " - " + nextMeal.getTime());
                } else {
                    tvNextMeal.setText("No upcoming meals");
                }
            }
        });
    }

    // --- DIALOG NHẬP HUYẾT ÁP (LƯU VÀO FIREBASE) ---
    private void showBPInputDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_bp_input, null);
        builder.setView(dialogView);

        EditText etSystolic = dialogView.findViewById(R.id.etSystolic);
        EditText etDiastolic = dialogView.findViewById(R.id.etDiastolic);
        Button btnSave = dialogView.findViewById(R.id.btnSaveBP);

        AlertDialog dialog = builder.create();

        btnSave.setOnClickListener(v -> {
            try {
                String sysStr = etSystolic.getText().toString();
                String diaStr = etDiastolic.getText().toString();

                if (sysStr.isEmpty() || diaStr.isEmpty()) {
                    Toast.makeText(this, "Enter values", Toast.LENGTH_SHORT).show();
                    return;
                }

                int systolic = Integer.parseInt(sysStr);
                int diastolic = Integer.parseInt(diaStr);

                // Lưu lên Firestore
                firestoreHelper.saveBPRecord(systolic, diastolic, new FirestoreHelper.OnTaskComplete() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(Home.this, "BP Saved!", Toast.LENGTH_SHORT).show();
                        loadLatestBP(); // Cập nhật lại màn hình
                        dialog.dismiss();
                    }

                    @Override
                    public void onFailure(String error) {
                        Toast.makeText(Home.this, "Error: " + error, Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid numbers", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    // --- DIALOG THÊM THUỐC (LƯU VÀO FIREBASE) ---
    private void showAddPrescriptionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_prescriptions, null);
        builder.setView(dialogView);

        Spinner spinnerMedicationType = dialogView.findViewById(R.id.spinnerMealType);
        EditText etMedicationTime = dialogView.findViewById(R.id.etMealTime);
        Button btnTimePicker = dialogView.findViewById(R.id.btnTimePicker);
        EditText etPrescriptionDetails = dialogView.findViewById(R.id.etMealDetails);
        CheckBox cbHasAlarm = dialogView.findViewById(R.id.cbHasAlarm);
        Button btnSavePrescription = dialogView.findViewById(R.id.btnSaveMeal);

        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(this,
                R.array.medication_types, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMedicationType.setAdapter(spinnerAdapter);

        AlertDialog dialog = builder.create();

        btnTimePicker.setOnClickListener(v -> showTimePicker(etMedicationTime));

        btnSavePrescription.setOnClickListener(v -> {
            String type = spinnerMedicationType.getSelectedItem().toString();
            String time = etMedicationTime.getText().toString();
            String details = etPrescriptionDetails.getText().toString();
            boolean alarm = cbHasAlarm.isChecked();

            if(time.isEmpty() || details.isEmpty()) return;

            Prescription p = new Prescription(type, time, details, alarm, R.drawable.antibiotic_icon);

            firestoreHelper.addPrescription(p, new FirestoreHelper.OnTaskComplete() {
                @Override
                public void onSuccess() {
                    Toast.makeText(Home.this, "Prescription Added!", Toast.LENGTH_SHORT).show();
                    loadPrescriptionData();
                    dialog.dismiss();
                }
                @Override
                public void onFailure(String error) {
                    Toast.makeText(Home.this, "Error: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    // --- DIALOG THÊM BỮA ĂN (LƯU VÀO FIREBASE) ---
    private void showAddFoodDialog() {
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
            String type = spinnerMealType.getSelectedItem().toString();
            String time = etMealTime.getText().toString();
            String details = etMealDetails.getText().toString();
            boolean alarm = cbHasAlarm.isChecked();

            if(time.isEmpty() || details.isEmpty()) return;

            Meal m = new Meal(type, time, details, alarm, R.drawable.meal_icon);

            firestoreHelper.addMeal(m, new FirestoreHelper.OnTaskComplete() {
                @Override
                public void onSuccess() {
                    Toast.makeText(Home.this, "Meal Added!", Toast.LENGTH_SHORT).show();
                    loadNextMeal();
                    dialog.dismiss();
                }
                @Override
                public void onFailure(String error) {
                    Toast.makeText(Home.this, "Error: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    // --- CÁC HÀM TIỆN ÍCH (GIỮ NGUYÊN) ---

    private void showTimePicker(EditText timeEditText) {
        Calendar calendar = Calendar.getInstance();
        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, hourOfDay, minute) -> {
                    String amPm = (hourOfDay < 12) ? "AM" : "PM";
                    int hour = (hourOfDay > 12) ? hourOfDay - 12 : hourOfDay;
                    if (hour == 0) hour = 12;
                    timeEditText.setText(String.format(Locale.getDefault(), "%02d:%02d %s", hour, minute, amPm));
                },
                calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false);
        timePickerDialog.show();
    }

    private void showProfilePopupMenu(View view) {
        PopupMenu popupMenu = new PopupMenu(this, view);
        popupMenu.getMenuInflater().inflate(R.menu.menu_layout, popupMenu.getMenu());

        // Ép hiển thị icon (Optional)
        try {
            java.lang.reflect.Field field = popupMenu.getClass().getDeclaredField("mPopup");
            field.setAccessible(true);
            Object menuPopupHelper = field.get(popupMenu);
            Class<?> classPopupHelper = Class.forName(menuPopupHelper.getClass().getName());
            java.lang.reflect.Method setForceShowIcon = classPopupHelper.getMethod("setForceShowIcon", boolean.class);
            setForceShowIcon.invoke(menuPopupHelper, true);
        } catch (Exception e) { e.printStackTrace(); }

        popupMenu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.logoutid) {
                mAuth.signOut();
                finish();
                startActivity(new Intent(this, MainActivity.class));
                return true;
            } else if (id == R.id.profileid) {
                startActivity(new Intent(Home.this, Profile.class));
                return true;
            }
            return false;
        });
        popupMenu.show();
    }

    private String getTimeBasedGreeting() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        if (hour >= 5 && hour < 12) return "Good Morning";
        if (hour >= 12 && hour < 17) return "Good Afternoon";
        if (hour >= 17 && hour < 21) return "Good Evening";
        return "Good Night";
    }

    private void setUserGreeting() {
        TextView tvGreeting = findViewById(R.id.tvGreeting);
        String userName = (mAuth.getCurrentUser() != null && mAuth.getCurrentUser().getEmail() != null)
                ? mAuth.getCurrentUser().getEmail().split("@")[0] : "User";
        tvGreeting.setText(getTimeBasedGreeting() + ", " + userName + "!");
    }

    private void setCurrentDate() {
        if (tvDate != null) {
            try {
                tvDate.setText(new SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(new Date()));
            } catch (Exception e) { tvDate.setText("Date unavailable"); }
        }
    }

    private void fetchHealthTip() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.adviceslip.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        HealthTipApi api = retrofit.create(HealthTipApi.class);
        api.getRandomHealthTip().enqueue(new Callback<HealthTipResponse>() {
            @Override
            public void onResponse(Call<HealthTipResponse> call, Response<HealthTipResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    tvTipTitle.setText("Health Tip");
                    tvTipContent.setText(response.body().getSlip().getAdvice());
                } else { showDefaultTip(); }
            }
            @Override
            public void onFailure(Call<HealthTipResponse> call, Throwable t) { showDefaultTip(); }
        });
    }

    private void showDefaultTip() {
        String[] tips = {
                "Drink at least 8 glasses of water daily", "Get 7-8 hours of sleep",
                "Exercise 30 mins daily", "Eat fruits and veggies"
        };
        tvTipTitle.setText("Health Tip");
        tvTipContent.setText(tips[new Random().nextInt(tips.length)]);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLatestBMI();
        loadLatestBP();
        loadPrescriptionData();
        loadNextMeal();
    }
}