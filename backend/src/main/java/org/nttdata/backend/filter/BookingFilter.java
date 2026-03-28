package org.nttdata.backend.filter;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class BookingFilter {

    private Long userId;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate checkInFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate checkOutTo;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDate getCheckInFrom() {
        return checkInFrom;
    }

    public void setCheckInFrom(LocalDate checkInFrom) {
        this.checkInFrom = checkInFrom;
    }

    public LocalDate getCheckOutTo() {
        return checkOutTo;
    }

    public void setCheckOutTo(LocalDate checkOutTo) {
        this.checkOutTo = checkOutTo;
    }
}
