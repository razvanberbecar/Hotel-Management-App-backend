package org.nttdata.backend.controller;

import lombok.RequiredArgsConstructor;
import org.nttdata.backend.dto.BookingDTO;
import org.nttdata.backend.filter.BookingFilter;
import org.nttdata.backend.service.BookingService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @GetMapping
    public List<BookingDTO> getAllBookings(@ModelAttribute BookingFilter filter){
        return bookingService.getAllBookings(filter);
    }

    @PostMapping
    public BookingDTO createBooking(@RequestBody BookingDTO bookingDTO){
        return bookingService.createBooking(bookingDTO);
    }

    @DeleteMapping("/{bookingId}")
    public BookingDTO deleteBooking(@PathVariable Long bookingId){
        return bookingService.delete(bookingId);
    }

    @PutMapping("/{bookingId}")
    public BookingDTO updateBooking(@PathVariable Long bookingId, @RequestBody BookingDTO bookingDTO){
        return bookingService.update(bookingId, bookingDTO);
    }

}
