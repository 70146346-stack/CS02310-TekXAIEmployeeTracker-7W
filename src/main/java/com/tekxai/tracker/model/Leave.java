package com.tekxai.tracker.model;

import com.tekxai.tracker.util.TimeUtils;

public class Leave {
    public static final String PENDING = "PENDING";
    public static final String APPROVED = "APPROVED";
    public static final String REJECTED = "REJECTED";

    public int id;
    public int userId;
    public String userName;   // filled for admin listing
    public String startDate;
    public String endDate;
    public String type;
    public String reason;
    public String status;

    public long days() {
        return TimeUtils.daysInclusive(startDate, endDate);
    }
}
