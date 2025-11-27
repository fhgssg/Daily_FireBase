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

public class PrescriptionsScheaduleActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private PrescriptionAdapter adapter;
    private List<Prescription> prescriptionList;
    private FirestoreHelper firestoreHelper;
    private Button btnAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_prescriptions_scheadule);

        firestoreHelper = new FirestoreHelper();

        // --- SỬA ID Ở ĐÂY ĐỂ KHỚP VỚI FILE XML CỦA BẠN ---
        // Trong file XML bạn gửi, ID là mealRV và addMealBTN
        recyclerView = findViewById(R.id.mealRV);
        btnAdd = findViewById(R.id.addMealBTN);
        // ------------------------------------------------

        // Kiểm tra null để tránh Crash
        if (recyclerView == null || btnAdd == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy ID trong XML", Toast.LENGTH_LONG).show();
            return;
        }

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        prescriptionList = new ArrayList<>();

        adapter = new PrescriptionAdapter(this, prescriptionList);
        recyclerView.setAdapter(adapter);

        loadPrescriptions();

        btnAdd.setOnClickListener(v -> showAddPrescriptionDialog());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void loadPrescriptions() {
        firestoreHelper.getAllPrescriptions(new FirestoreHelper.OnPrescriptionsLoaded() {
            @Override
            public void onLoaded(List<Prescription> list) {
                prescriptionList.clear();
                prescriptionList.addAll(list);
                adapter.notifyDataSetChanged();
            }
        });
    }

    private void showAddPrescriptionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_prescriptions, null);
        builder.setView(dialogView);

        // Các ID này nằm trong file dialog_add_prescriptions.xml
        // Nếu báo lỗi đỏ, hãy kiểm tra lại file đó
        Spinner spinner = dialogView.findViewById(R.id.spinnerMealType);
        EditText etTime = dialogView.findViewById(R.id.etMealTime);
        EditText etDetails = dialogView.findViewById(R.id.etMealDetails);
        CheckBox cbAlarm = dialogView.findViewById(R.id.cbHasAlarm);
        Button btnSave = dialogView.findViewById(R.id.btnSaveMeal);
        Button btnTime = dialogView.findViewById(R.id.btnTimePicker);

        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(this,
                R.array.medication_types, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerAdapter);

        AlertDialog dialog = builder.create();

        btnTime.setOnClickListener(v -> showTimePicker(etTime));

        btnSave.setOnClickListener(v -> {
            savePrescription(spinner, etTime, etDetails, cbAlarm, dialog);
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

    private void savePrescription(Spinner spinner, EditText etTime, EditText etDetails, CheckBox cbAlarm, AlertDialog dialog) {
        String type = spinner.getSelectedItem().toString();
        String time = etTime.getText().toString();
        String details = etDetails.getText().toString();
        boolean alarm = cbAlarm.isChecked();

        if (time.isEmpty() || details.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Prescription p = new Prescription(type, time, details, alarm, R.drawable.antibiotic_icon);

        firestoreHelper.addPrescription(p, new FirestoreHelper.OnTaskComplete() {
            @Override
            public void onSuccess() {
                Toast.makeText(PrescriptionsScheaduleActivity.this, "Prescription Added!", Toast.LENGTH_SHORT).show();
                loadPrescriptions();
                dialog.dismiss();
            }
            @Override
            public void onFailure(String error) {
                Toast.makeText(PrescriptionsScheaduleActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}