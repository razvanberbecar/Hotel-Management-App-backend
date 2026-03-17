package org.nttdata.backend.service;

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
        //TODO: Figure out overlapping dates!!

        // 1. Fetch the actual managed User entity
        User user = userRepository.findById(bookingDTO.getUser().userId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));

        // 2. Fetch the actual managed Room entities from the DB
        List<Room> rooms = roomRepository.findAllById(bookingDTO.getRoomIds());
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

        // 1. Fetch managed User
        User managedUser = userRepository.findById(bookingDTO.getUser().userId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));

        // 2. Fetch managed Rooms and wrap in a MUTABLE ArrayList
        List<Room> managedRooms = new ArrayList<>(roomRepository.findAllById(bookingDTO.getRoomIds()));

        // 3. Update the fields
        booking.setCheckInDate(bookingDTO.getCheckInDate());
        booking.setCheckOutDate(bookingDTO.getCheckOutDate());
        booking.setUser(managedUser);
        booking.setRooms(managedRooms); // Hibernate is happy with ArrayList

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
