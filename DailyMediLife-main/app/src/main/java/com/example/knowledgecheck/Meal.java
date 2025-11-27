package com.example.knowledgecheck;

public class Meal {
    private String mealType;
    private String time;
    private String details;
    private boolean hasAlarm;
    private int icon;

    public Meal() {} // Bắt buộc cho Firestore

    public Meal(String mealType, String time, String details, boolean hasAlarm, int icon) {
        this.mealType = mealType;
        this.time = time;
        this.details = details;
        this.hasAlarm = hasAlarm;
        this.icon = icon;
    }

    public String getMealType() { return mealType; }
    public String getTime() { return time; }

    // Adapter đang gọi getDescription(), nên ta trả về details
    public String getDescription() { return details; }
    public String getDetails() { return details; }

    // Adapter đang gọi isAlarmOn(), nên ta trả về hasAlarm
    public boolean isAlarmOn() { return hasAlarm; }
    public void setAlarmOn(boolean hasAlarm) { this.hasAlarm = hasAlarm; }

    // Adapter gọi getIconRes()
    public int getIconRes() { return icon; }
}