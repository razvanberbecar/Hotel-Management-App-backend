package org.nttdata.backend.service;
import java.lang.Math;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.nttdata.backend.dto.BookingDTO;
import org.nttdata.backend.dto.BookingMapper;
import org.nttdata.backend.dto.RoomDTO;
import org.nttdata.backend.dto.UserMapper;
import org.nttdata.backend.model.Booking;
import org.nttdata.backend.model.Room;
import org.nttdata.backend.model.User;
import org.nttdata.backend.repository.BookingRepository;
import org.nttdata.backend.repository.RoomRepository;
import org.nttdata.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.awt.print.Book;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final UserService userService;
    private final RoomService roomService;
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;

    public List<BookingDTO> getAllBookings(){
        return bookingRepository.findAll().stream().map(BookingMapper::bookingToBookingDTO).toList();
    }

    public BookingDTO createBooking(BookingDTO bookingDTO){

        User user = userRepository.findById(bookingDTO.getUser().userId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));

        List<Room> rooms = roomRepository.findAllById(bookingDTO.getRoomIds());

        for(Room room: rooms){
            List<Booking> bookings=room.getBookings();
            for (Booking b : bookings) {
                boolean overlaps = bookingDTO.getCheckInDate().isBefore(b.getCheckOutDate())
                        && bookingDTO.getCheckOutDate().isAfter(b.getCheckInDate());

                if (overlaps) {
                    throw new ResponseStatusException(BAD_REQUEST,
                            "Room " + room.getRoomNumber() + " is not available for the selected dates");
                }
            }
        }

        Booking booking=new Booking();
        booking.setUser(user);
        booking.setRooms(rooms);
        booking.setCheckInDate(bookingDTO.getCheckInDate());
        booking.setCheckOutDate(bookingDTO.getCheckOutDate());

        Booking savedB= bookingRepository.save(booking);
        return BookingMapper.bookingToBookingDTO(savedB);
    }


    public BookingDTO delete(Long bookingId) throws ResponseStatusException {
        Optional<Booking> booking = bookingRepository.findById(bookingId);
        if (booking.isPresent()) {
            BookingDTO bdto=BookingMapper.bookingToBookingDTO(booking.get());
            bookingRepository.deleteById(bookingId);
            return bdto;
        } else {
            throw new ResponseStatusException(BAD_REQUEST, "Booking with id " + bookingId + " does not exist");
        }
    }

    public BookingDTO update(Long oldId, BookingDTO bookingDTO) {
        Booking booking = bookingRepository.findById(oldId)
                .orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "Booking not found"));

        User managedUser = userRepository.findById(bookingDTO.getUser().userId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));

        // Extract room IDs from the rooms list if roomIds is empty
        List<Long> roomIds = bookingDTO.getRoomIds();
        if (roomIds == null || roomIds.isEmpty()) {
            roomIds = bookingDTO.getRooms().stream()
                    .map(RoomDTO::getRoomID)
                    .toList();
        }

        List<Room> managedRooms = roomRepository.findAllById(roomIds);

        booking.setCheckInDate(bookingDTO.getCheckInDate());
        booking.setCheckOutDate(bookingDTO.getCheckOutDate());
        booking.setUser(managedUser);

        booking.getRooms().clear();
        booking.getRooms().addAll(managedRooms);

        bookingRepository.save(booking);
        return BookingMapper.bookingToBookingDTO(booking);
    }



    public BookingDTO getBookingById(Long bookingId){
        return bookingRepository.findById(bookingId).map(BookingMapper::bookingToBookingDTO).
                orElseThrow(()-> new ResponseStatusException(BAD_REQUEST, "Booking with id " + bookingId + " does not exist"));
    }

    public List<BookingDTO> getBookingsByUser(Long userId){
        User user = UserMapper.mapUserDTOToUser(userService.getUserById(userId));
        return bookingRepository.findByUser(user).stream()
                .map(BookingMapper::bookingToBookingDTO)
                .toList();
    }

    public List<BookingDTO> getBookingsByRoomId(Long roomId) {
        RoomDTO roomDTO = roomService.getRoomById(roomId);
        Room room = new Room();
        room.setRoomID(roomId);
        return bookingRepository.findByRooms(List.of(room)).stream()
                .map(BookingMapper::bookingToBookingDTO)
                .toList();
    }

}
