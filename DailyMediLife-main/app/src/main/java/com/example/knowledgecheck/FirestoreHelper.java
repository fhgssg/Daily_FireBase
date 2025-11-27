package com.example.knowledgecheck;

import android.util.Log;
import androidx.annotation.NonNull;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirestoreHelper {
    private final FirebaseFirestore db;
    private final String userId;

    public FirestoreHelper() {
        db = FirebaseFirestore.getInstance();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        userId = (user != null) ? user.getUid() : "guest_unknown";
    }

    // ==================== 1. BMI ====================
    public void saveBMIRecord(float height, float weight, float bmi, String category, final OnTaskComplete listener) {
        Map<String, Object> data = new HashMap<>();
        data.put("height", height);
        data.put("weight", weight);
        data.put("bmi", bmi);
        data.put("category", category);
        data.put("timestamp", System.currentTimeMillis());

        db.collection("users").document(userId).collection("bmi_history")
                .add(data)
                .addOnSuccessListener(doc -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void getLatestBMIRecord(final OnDataLoaded listener) {
        db.collection("users").document(userId).collection("bmi_history")
                .orderBy("timestamp", Query.Direction.DESCENDING).limit(1).get()
                .addOnSuccessListener(snapshots -> {
                    if (!snapshots.isEmpty()) {
                        Double h = snapshots.getDocuments().get(0).getDouble("height");
                        Double w = snapshots.getDocuments().get(0).getDouble("weight");
                        Double b = snapshots.getDocuments().get(0).getDouble("bmi");
                        listener.onLoaded(
                                h != null ? h.floatValue() : 0,
                                w != null ? w.floatValue() : 0,
                                b != null ? b.floatValue() : 0
                        );
                    } else {
                        listener.onLoaded(0, 0, 0);
                    }
                })
                .addOnFailureListener(e -> listener.onLoaded(0, 0, 0));
    }

    // ==================== 2. HUYẾT ÁP (Blood Pressure) ====================
    public void saveBPRecord(int systolic, int diastolic, final OnTaskComplete listener) {
        Map<String, Object> data = new HashMap<>();
        data.put("systolic", systolic);
        data.put("diastolic", diastolic);
        data.put("timestamp", System.currentTimeMillis());

        db.collection("users").document(userId).collection("bp_history")
                .add(data)
                .addOnSuccessListener(doc -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void getLatestBPRecord(final OnBPLoaded listener) {
        db.collection("users").document(userId).collection("bp_history")
                .orderBy("timestamp", Query.Direction.DESCENDING).limit(1).get()
                .addOnSuccessListener(snapshots -> {
                    if (!snapshots.isEmpty()) {
                        Long sys = snapshots.getDocuments().get(0).getLong("systolic");
                        Long dia = snapshots.getDocuments().get(0).getLong("diastolic");
                        listener.onLoaded(sys != null ? sys.intValue() : 0, dia != null ? dia.intValue() : 0);
                    } else {
                        listener.onLoaded(0, 0);
                    }
                });
    }

    // ==================== 3. THUỐC (Prescriptions) ====================
    public void addPrescription(Prescription prescription, final OnTaskComplete listener) {
        db.collection("users").document(userId).collection("prescriptions")
                .add(prescription)
                .addOnSuccessListener(doc -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void getAllPrescriptions(final OnPrescriptionsLoaded listener) {
        db.collection("users").document(userId).collection("prescriptions")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Prescription> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Prescription p = doc.toObject(Prescription.class);
                        list.add(p);
                    }
                    listener.onLoaded(list);
                })
                .addOnFailureListener(e -> listener.onLoaded(new ArrayList<>()));
    }

    // ==================== 4. ĂN UỐNG (Meals) ====================
    public void addMeal(Meal meal, final OnTaskComplete listener) {
        db.collection("users").document(userId).collection("meals")
                .add(meal)
                .addOnSuccessListener(doc -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void getAllMeals(final OnMealsLoaded listener) {
        db.collection("users").document(userId).collection("meals")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Meal> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Meal m = doc.toObject(Meal.class);
                        list.add(m);
                    }
                    listener.onLoaded(list);
                })
                .addOnFailureListener(e -> listener.onLoaded(new ArrayList<>()));
    }

    // ==================== 5. CÔNG VIỆC (Tasks) ====================
    public void addTask(Task task, final OnTaskComplete listener) {
        db.collection("users").document(userId).collection("tasks")
                .add(task)
                .addOnSuccessListener(doc -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void getAllTasks(final OnTasksLoaded listener) {
        db.collection("users").document(userId).collection("tasks")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Task> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Task t = doc.toObject(Task.class);
                        list.add(t);
                    }
                    listener.onLoaded(list);
                })
                .addOnFailureListener(e -> listener.onLoaded(new ArrayList<>()));
    }

    // ==================== INTERFACES ====================
    public interface OnTaskComplete {
        void onSuccess();
        void onFailure(String error);
    }
    public interface OnDataLoaded { void onLoaded(float height, float weight, float bmi); }
    public interface OnBPLoaded { void onLoaded(int systolic, int diastolic); }

    public interface OnPrescriptionsLoaded { void onLoaded(List<Prescription> prescriptions); }
    public interface OnMealsLoaded { void onLoaded(List<Meal> meals); }
    public interface OnTasksLoaded { void onLoaded(List<Task> tasks); }
}