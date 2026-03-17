package org.nttdata.backend.repository;

import org.nttdata.backend.model.Booking;
import org.nttdata.backend.model.Room;
import org.nttdata.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    public Booking findByBookingId(Long bookingId);

    List<Booking> findByUser(User user);

    List<Booking> findByRooms(List<Room> rooms);

    Booking findByCheckInDateBetween(LocalDate startDate, LocalDate endDate);

    Booking findByUserAndCheckInDateBetween(User user, LocalDate startDate, LocalDate endDate);

    Booking findByCheckInDateLessThanEqualAndCheckOutDateGreaterThanEqual(LocalDate checkOutDate, LocalDate checkInDate);

}
