package org.nttdata.backend.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.nttdata.backend.dto.BookingDTO;
import org.nttdata.backend.dto.BookingMapper;
import org.nttdata.backend.dto.RoomDTO;
import org.nttdata.backend.dto.UserMapper;
import org.nttdata.backend.filter.BookingFilter;
import org.nttdata.backend.model.Booking;
import org.nttdata.backend.model.Room;
import org.nttdata.backend.model.User;
import org.nttdata.backend.repository.BookingRepository;
import org.nttdata.backend.repository.RoomRepository;
import org.nttdata.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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

    public List<BookingDTO> getAllBookings() {
        return getAllBookings(new BookingFilter());
    }

    public List<BookingDTO> getAllBookings(BookingFilter filter) {
        BookingFilter safeFilter = filter == null ? new BookingFilter() : filter;
        validateBookingFilters(safeFilter);

        return bookingRepository.findAll().stream()
                .filter(booking -> safeFilter.getUserId() == null
                        || booking.getUser().getUserId().equals(safeFilter.getUserId()))
                .filter(booking -> safeFilter.getCheckInFrom() == null
                        || !booking.getCheckInDate().isBefore(safeFilter.getCheckInFrom()))
                .filter(booking -> safeFilter.getCheckOutTo() == null
                        || !booking.getCheckOutDate().isAfter(safeFilter.getCheckOutTo()))
                .map(BookingMapper::bookingToBookingDTO)
                .toList();
    }

    public BookingDTO createBooking(BookingDTO bookingDTO) {
        validateBookingDates(bookingDTO.getCheckInDate(), bookingDTO.getCheckOutDate());

        User user = userRepository.findById(bookingDTO.getUser().userId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));

        List<Room> rooms = roomRepository.findAllById(bookingDTO.getRoomIds());

        for (Room room : rooms) {
            for (Booking booking : room.getBookings()) {
                boolean overlaps = bookingDTO.getCheckInDate().isBefore(booking.getCheckOutDate())
                        && bookingDTO.getCheckOutDate().isAfter(booking.getCheckInDate());

                if (overlaps) {
                    throw new ResponseStatusException(
                            BAD_REQUEST,
                            "Room " + room.getRoomNumber() + " is not available for the selected dates"
                    );
                }
            }
        }

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setRooms(rooms);
        booking.setCheckInDate(bookingDTO.getCheckInDate());
        booking.setCheckOutDate(bookingDTO.getCheckOutDate());

        return BookingMapper.bookingToBookingDTO(bookingRepository.save(booking));
    }

    public BookingDTO delete(Long bookingId) throws ResponseStatusException {
        Optional<Booking> booking = bookingRepository.findById(bookingId);
        if (booking.isPresent()) {
            BookingDTO bookingDTO = BookingMapper.bookingToBookingDTO(booking.get());
            bookingRepository.deleteById(bookingId);
            return bookingDTO;
        }

        throw new ResponseStatusException(BAD_REQUEST, "Booking with id " + bookingId + " does not exist");
    }

    public BookingDTO update(Long bookingId, BookingDTO bookingDTO) {
        validateBookingDates(bookingDTO.getCheckInDate(), bookingDTO.getCheckOutDate());

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "Booking not found"));

        User managedUser = userRepository.findById(bookingDTO.getUser().userId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));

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

    public BookingDTO getBookingById(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .map(BookingMapper::bookingToBookingDTO)
                .orElseThrow(() -> new ResponseStatusException(
                        BAD_REQUEST,
                        "Booking with id " + bookingId + " does not exist"
                ));
    }

    public List<BookingDTO> getBookingsByUser(Long userId) {
        User user = UserMapper.mapUserDTOToUser(userService.getUserById(userId));
        return bookingRepository.findByUser(user).stream()
                .map(BookingMapper::bookingToBookingDTO)
                .toList();
    }

    public List<BookingDTO> getBookingsByRoomId(Long roomId) {
        roomService.getRoomById(roomId);
        Room room = new Room();
        room.setRoomID(roomId);
        return bookingRepository.findByRooms(List.of(room)).stream()
                .map(BookingMapper::bookingToBookingDTO)
                .toList();
    }

    private void validateBookingDates(LocalDate checkInDate, LocalDate checkOutDate) {
        if (checkInDate == null || checkOutDate == null) {
            throw new ResponseStatusException(BAD_REQUEST, "checkInDate and checkOutDate are required");
        }

        if (!checkOutDate.isAfter(checkInDate)) {
            throw new ResponseStatusException(BAD_REQUEST, "checkOutDate must be after checkInDate");
        }
    }

    private void validateBookingFilters(BookingFilter filter) {
        if (filter.getUserId() != null && filter.getUserId() < 1) {
            throw new ResponseStatusException(BAD_REQUEST, "userId must be greater than 0");
        }

        if (filter.getCheckInFrom() != null
                && filter.getCheckOutTo() != null
                && filter.getCheckInFrom().isAfter(filter.getCheckOutTo())) {
            throw new ResponseStatusException(BAD_REQUEST, "checkInFrom must be before or equal to checkOutTo");
        }
    }
}
