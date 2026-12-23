package src.rehri.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Sighting {
    private final int vendorId;
    private final int zoneId;
    private final LocalDateTime time;
    private final int reporterId;

    public Sighting(int vendorId, int zoneId, LocalDateTime time, int reporterId) {
        this.vendorId = vendorId;
        this.zoneId = zoneId;
        this.time = time;
        this.reporterId = reporterId;
    }

    public int getVendorId() { return vendorId; }
    public int getZoneId() { return zoneId; }
    public LocalDateTime getTime() { return time; }
    public int getReporterId() { return reporterId; }

    // converting normal time to smth like 1040 so we can sort and take medians easily
    public int getMinuteOfDay() {
         return time.getHour() * 60 + time.getMinute();
    }

    public boolean isWeekend() {
        DayOfWeek day = time.getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }

    @Override
    public String toString() {
        return "vendor " + vendorId + " at zone " + zoneId + " on " + time;
    }
}
