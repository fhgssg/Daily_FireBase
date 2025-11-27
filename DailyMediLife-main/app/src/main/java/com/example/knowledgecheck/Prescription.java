package com.example.knowledgecheck;

public class Prescription {
    private String medicationType;
    private String time;
    private String details;
    private boolean hasAlarm;
    private int icon;

    public Prescription() {}

    public Prescription(String medicationType, String time, String details, boolean hasAlarm, int icon) {
        this.medicationType = medicationType;
        this.time = time;
        this.details = details;
        this.hasAlarm = hasAlarm;
        this.icon = icon;
    }

    public String getMedicationType() { return medicationType; }
    public String getTime() { return time; }
    public String getDetails() { return details; }

    // Thêm hàm này nếu Adapter gọi
    public boolean hasAlarm() { return hasAlarm; }
    public boolean isHasAlarm() { return hasAlarm; } // Dự phòng

    public int getIconRes() { return icon; }
}