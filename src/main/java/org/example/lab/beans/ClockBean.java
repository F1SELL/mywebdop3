package org.example.lab.beans;


import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;
@Named
@SessionScoped
public class ClockBean implements Serializable {
    private boolean clockOn = true;
    private String displayData;

    @PostConstruct
    public void init() {
        updateTime();
    }

    public void updateTime() {
        this.displayData = formatTimeForDisplay();
        System.out.println("Time updated: " + displayData);
    }

    private String formatTimeForDisplay() {
        LocalDateTime now = LocalDateTime.now();

        int hours = now.getHour();
        int minutes = now.getMinute();
        String amPm = hours >= 12 ? "PM" : "AM";

        if (hours > 12) hours -= 12;
        else if (hours == 0) hours = 12;

        String timeStr = String.format("%02d", hours) + String.format("%02d", minutes);
        if (timeStr.startsWith("0")) {
            timeStr = " " + timeStr.substring(1);
        }

        String month = String.format("%02d", now.getMonthValue());
        String day = String.format("%02d", now.getDayOfMonth());
        String year = String.valueOf(now.getYear()).substring(2);

        if (month.startsWith("0")) month = " " + month.substring(1);
        if (day.startsWith("0")) day = " " + day.substring(1);

        return timeStr + amPm + month + day + year;
    }

    public String getDisplayData() {
        return displayData;
    }

    public String getChar(int index) {
        if (displayData != null && index < displayData.length()) {
            return String.valueOf(displayData.charAt(index));
        }
        return "0";
    }

    public void toggleClock() {
        clockOn = !clockOn;
    }

    public boolean isClockOn() {
        return clockOn;
    }
}