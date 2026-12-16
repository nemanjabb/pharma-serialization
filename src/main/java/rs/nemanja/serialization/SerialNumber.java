package rs.nemanja.serialization;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record SerialNumber(String gtin, String serial, String batch, LocalDate expiry) {

    public SerialNumber {
        if(gtin == null || !gtin.matches("\\d{14}")) {
            throw new IllegalArgumentException("GTIN must have 14 digits");
        }

        if(serial == null || serial.isBlank() || serial.length() > 20) {
            throw new IllegalArgumentException("Serial can not be null and length must be less or equals than 20 chars");
        }

        if(batch == null || batch.isBlank()) {
            throw new IllegalArgumentException("Batch can not be empty");
        }

        if(expiry == null) {
            throw new IllegalArgumentException("expiry can not be null");
        }
    }

    public boolean isExpired() {
        return expiry.isBefore(LocalDate.now());
    }

    public long daysUntilExpiry() {
        return ChronoUnit.DAYS.between(LocalDate.now(), expiry);
    }

    public boolean expiresWithin(int days) {
        if(isExpired()) {
            return false;
        }

        var daysLeft = daysUntilExpiry();
        return daysLeft <= days;
    }

}
