package com.example.knowledgecheck;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

// 1. Thay thế Import Database cũ bằng FirestoreHelper (Nếu import báo đỏ, hãy kiểm tra lại package)
// import com.example.knowledgecheck.BMIDatabaseHelper; <--- Bỏ dòng này

public class BMICalculateActivity extends AppCompatActivity {
    private EditText etHeight, etWeight;
    private TextView tvBmiValue, tvBmiCategory;
    private Button btnEdit, btnCalculate;
    private boolean isEditing = false;

    // 2. Thay thế biến Database Helper
    // private BMIDatabaseHelper dbHelper; <--- Bỏ dòng này
    private FirestoreHelper firestoreHelper; // <--- Thêm dòng này

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bmicalculate);

        // 3. Khởi tạo FirestoreHelper thay vì BMIDatabaseHelper
        // dbHelper = new BMIDatabaseHelper(this); <--- Bỏ dòng này
        firestoreHelper = new FirestoreHelper(); // <--- Thêm dòng này

        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);
        tvBmiValue = findViewById(R.id.tvBmiValue);
        tvBmiCategory = findViewById(R.id.tvBmiCategory);
        btnEdit = findViewById(R.id.btnEdit);
        btnCalculate = findViewById(R.id.btnSave);

        // Tải dữ liệu từ Cloud
        loadLatestBMIRecord();

        // Khởi tạo ở chế độ xem
        setEditMode(false);

        btnEdit.setOnClickListener(v -> toggleEditMode());
        btnCalculate.setOnClickListener(v -> {
            // Logic tính toán và lưu được gọi ở đây
            calculateAndDisplayBMI();
        });
    }

    private void loadLatestBMIRecord() {
        // 4. Sửa logic lấy dữ liệu (Vì lấy từ mạng nên cần lắng nghe kết quả trả về)
        firestoreHelper.getLatestBMIRecord(new FirestoreHelper.OnDataLoaded() {
            @Override
            public void onLoaded(float height, float weight, float bmi) {
                if (bmi > 0) { // Nếu có dữ liệu
                    etHeight.setText(String.valueOf(height));
                    etWeight.setText(String.valueOf(weight));
                    displayBMIResults(bmi);
                }
            }
        });
    }

    private void toggleEditMode() {
        setEditMode(!isEditing);
    }

    private void setEditMode(boolean editing) {
        isEditing = editing;

        etHeight.setEnabled(isEditing);
        etWeight.setEnabled(isEditing);
        btnCalculate.setEnabled(isEditing);
        btnCalculate.setBackgroundTintList(ColorStateList.valueOf(
                isEditing ? getResources().getColor(R.color.darkBlue) :
                        getResources().getColor(R.color.gray)));

        // 5. Việt hóa nút bấm
        btnEdit.setText(isEditing ? "Hủy" : "Sửa");

        if (!isEditing) {
            etHeight.clearFocus();
            etWeight.clearFocus();
        }
    }

    private boolean calculateAndDisplayBMI() {
        try {
            float height = Float.parseFloat(etHeight.getText().toString());
            float weight = Float.parseFloat(etWeight.getText().toString());

            if (height <= 0 || weight <= 0) {
                // 6. Việt hóa thông báo lỗi
                Toast.makeText(this, "Vui lòng nhập số hợp lệ", Toast.LENGTH_SHORT).show();
                return false;
            }

            float bmi = calculateBMI(height, weight);
            displayBMIResults(bmi);

            // Lấy phân loại (đã được Việt hóa trong hàm displayBMIResults)
            String category = tvBmiCategory.getText().toString();

            // 7. Sửa logic LƯU dữ liệu lên Firestore
            Toast.makeText(this, "Đang lưu...", Toast.LENGTH_SHORT).show();
            btnCalculate.setEnabled(false); // Khóa nút tạm thời

            firestoreHelper.saveBMIRecord(height, weight, bmi, category, new FirestoreHelper.OnTaskComplete() {
                @Override
                public void onSuccess() {
                    Toast.makeText(BMICalculateActivity.this, "Đã lưu thành công!", Toast.LENGTH_SHORT).show();
                    setEditMode(false); // Lưu xong mới tắt chế độ sửa
                    btnCalculate.setEnabled(true);
                }

                @Override
                public void onFailure(String error) {
                    Toast.makeText(BMICalculateActivity.this, "Lỗi: " + error, Toast.LENGTH_SHORT).show();
                    btnCalculate.setEnabled(true);
                }
            });

            return true;

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Vui lòng nhập đúng định dạng số", Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    private float calculateBMI(float heightCm, float weightKg) {
        float heightM = heightCm / 100;
        return weightKg / (heightM * heightM);
    }

    private void displayBMIResults(float bmi) {
        float roundedBMI = Math.round(bmi * 10) / 10f;
        tvBmiValue.setText(String.valueOf(roundedBMI));

        // 8. Việt hóa kết quả phân loại
        String category;
        int colorRes;

        if (bmi < 18.5) {
            category = "Thiếu cân"; // Underweight
            colorRes = R.color.bmi_underweight;
        } else if (bmi < 25) {
            category = "Bình thường"; // Normal
            colorRes = R.color.bmi_normal;
        } else if (bmi < 30) {
            category = "Thừa cân"; // Overweight
            colorRes = R.color.bmi_overweight;
        } else {
            category = "Béo phì"; // Obese
            colorRes = R.color.bmi_obese;
        }

        tvBmiCategory.setText(category);
        tvBmiCategory.setBackgroundResource(colorRes);

        // Việt hóa thông báo kết quả
        String message = "BMI của bạn: " + roundedBMI + " (" + category + ")";
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    // 9. Xóa hàm onDestroy đóng DB cũ (không cần thiết với Firestore)
    /*
    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
    */
}