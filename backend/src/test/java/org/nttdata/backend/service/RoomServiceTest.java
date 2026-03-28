package org.nttdata.backend.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.nttdata.backend.dto.RoomDTO;
import org.nttdata.backend.filter.RoomFilter;
import org.nttdata.backend.model.Room;
import org.nttdata.backend.repository.RoomRepository;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private RoomService roomService;

    @Test
    void testCreateRoom() {
        RoomDTO request = new RoomDTO(null, new BigDecimal("300"), 2, " 101 ", true);
        Room savedRoom = new Room(new BigDecimal("300.00"), 2, "101", true);
        savedRoom.setRoomID(1L);

        when(roomRepository.existsByRoomNumberIgnoreCase("101")).thenReturn(false);
        when(roomRepository.save(any(Room.class))).thenReturn(savedRoom);

        RoomDTO result = roomService.createRoom(request);

        assertEquals(1L, result.getRoomID());
        assertEquals(new BigDecimal("300.00"), result.getPrice());
        assertEquals(2, result.getCapacity());
        assertEquals("101", result.getRoomNumber());
        assertEquals(true, result.isPetFriendly());
    }

    @Test
    void testCreateRoomWhenRoomNumberAlreadyExists() {
        RoomDTO request = new RoomDTO(null, new BigDecimal("300.00"), 2, "101", true);

        when(roomRepository.existsByRoomNumberIgnoreCase("101")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> roomService.createRoom(request)
        );

        assertEquals(CONFLICT, exception.getStatusCode());
    }

    @Test
    void testCreateRoomWhenCapacityIsInvalid() {
        RoomDTO request = new RoomDTO(null, new BigDecimal("300.00"), 0, "101", true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> roomService.createRoom(request)
        );

        assertEquals(BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void testGetRoomById() {
        Room room = new Room(new BigDecimal("450.00"), 3, "201", false);
        room.setRoomID(5L);

        when(roomRepository.findById(5L)).thenReturn(Optional.of(room));

        RoomDTO result = roomService.getRoomById(5L);

        assertEquals(5L, result.getRoomID());
        assertEquals("201", result.getRoomNumber());
        assertEquals(new BigDecimal("450.00"), result.getPrice());
    }

    @Test
    void testGetRoomByIdWhenRoomDoesNotExist() {
        when(roomRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> roomService.getRoomById(99L)
        );

        assertEquals(NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void testGetAllRoomsWithFilters() {
        Room room = new Room(new BigDecimal("200.00"), 2, "102", true);
        room.setRoomID(2L);

        when(roomRepository.findByPetFriendlyAndCapacityGreaterThanEqualAndPriceLessThanEqualOrderByRoomNumberAsc(
                true,
                2,
                new BigDecimal("500.00")
        )).thenReturn(List.of(room));

        List<RoomDTO> result = roomService.getAllRooms(true, 2, new BigDecimal("500.00"));

        assertEquals(1, result.size());
        assertEquals("102", result.getFirst().getRoomNumber());
    }

    @Test
    void testDeleteRoom() {
        Room room = new Room(new BigDecimal("200.00"), 2, "102", true);
        room.setRoomID(7L);

        when(roomRepository.findById(7L)).thenReturn(Optional.of(room));

        roomService.deleteRoom(7L);

        verify(roomRepository).delete(room);
    }

    @Test
    void testGetAllRoomsUsingRoomFilter() {
        Room matchingRoom = new Room(new BigDecimal("250.00"), 3, "103", true);
        matchingRoom.setRoomID(3L);

        Room wrongPrice = new Room(new BigDecimal("80.00"), 3, "104", true);
        wrongPrice.setRoomID(4L);

        Room wrongPetFriendly = new Room(new BigDecimal("250.00"), 3, "105", false);
        wrongPetFriendly.setRoomID(5L);

        when(roomRepository.findAll()).thenReturn(List.of(matchingRoom, wrongPrice, wrongPetFriendly));

        RoomFilter filter = new RoomFilter();
        filter.setMinPrice(new BigDecimal("100.00"));
        filter.setMaxPrice(new BigDecimal("300.00"));
        filter.setMinCapacity(2);
        filter.setPetFriendly(true);

        List<RoomDTO> result = roomService.getAllRooms(filter);

        assertEquals(1, result.size());
        assertEquals("103", result.getFirst().getRoomNumber());
        assertEquals(true, result.getFirst().isPetFriendly());
    }
}
