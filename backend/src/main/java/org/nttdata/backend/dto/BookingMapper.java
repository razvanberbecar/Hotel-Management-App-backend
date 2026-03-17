package org.nttdata.backend.dto;

import org.nttdata.backend.model.Booking;
import org.nttdata.backend.model.Room;
import org.nttdata.backend.model.User;
import org.springframework.stereotype.Component;

@Component
public class BookingMapper {

    public static BookingDTO bookingToBookingDTO(Booking booking){
        if (booking==null)
            return null;

        BookingDTO bookingDTO = new BookingDTO();
        bookingDTO.setBookingId(bookingDTO.getBookingId());
        bookingDTO.setBookingId(booking.getBookingId());
        bookingDTO.setCheckInDate(booking.getCheckInDate());
        bookingDTO.setCheckOutDate(booking.getCheckOutDate());
        bookingDTO.setTotalPrice(booking.getBookingPrice());
        bookingDTO.setRooms(
                booking.getRooms().stream().map(room->new RoomDTO(room.getRoomID(), room.getPrice(),room.getCapacity(), room.getRoomNumber(), room.isPetFriendly()))
                .toList()
        );
        bookingDTO.setUser(new UserDTO(booking.getUser().getUserId(),booking.getUser().getUsername(),booking.getUser().getPassword(), booking.getUser().getRole() ,booking.getUser().getPhoneNumber()));
        return bookingDTO;
    }

    public static Booking bookingDTOToBooking(BookingDTO bookingDTO){
        if(bookingDTO==null){
            return null;
        }
        Booking booking = new Booking();
        booking.setBookingId(bookingDTO.getBookingId());
        booking.setCheckInDate(bookingDTO.getCheckInDate());
        booking.setCheckOutDate(bookingDTO.getCheckOutDate());
        booking.setRooms(bookingDTO.getRooms().stream()
                .map(roomDTO -> new Room(roomDTO.getPrice(), roomDTO.getCapacity(), roomDTO.getRoomNumber(), roomDTO.isPetFriendly()))
                .toList());
        booking.setUser(new User(bookingDTO.getUser().userId(), bookingDTO.getUser().username(), bookingDTO.getUser().password(), bookingDTO.getUser().role(), bookingDTO.getUser().phoneNumber()));
        return booking;
    }
}
