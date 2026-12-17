package com.tekxai.tracker.model;

public class Report {
    public static final String STATUS_AGENDA = "AGENDA";
    public static final String STATUS_SUBMITTED = "SUBMITTED";

    public int id;
    public int userId;
    public String date;
    public String agenda;
    public String notes;
    public String activities; // comma separated
    public long hoursMs;
    public String status;

    public boolean isSubmitted() {
        return STATUS_SUBMITTED.equals(status);
    }
}
