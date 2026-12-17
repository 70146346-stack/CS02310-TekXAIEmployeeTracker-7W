package com.tekxai.tracker.model;

public class User {
    public int id;
    public String name;
    public String email;
    public String role;       // EMPLOYEE or ADMIN
    public String department;
    public String shiftName;
    public String shiftStart; // HH:mm
    public String shiftEnd;   // HH:mm

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public String initials() {
        if (name == null || name.trim().isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        String first = parts[0].substring(0, 1);
        String second = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (first + second).toUpperCase();
    }
}
