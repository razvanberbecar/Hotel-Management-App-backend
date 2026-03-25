package org.nttdata.backend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import org.nttdata.backend.dto.RoomDTO;
import org.nttdata.backend.filter.RoomFilter;
import org.nttdata.backend.model.Room;
import org.nttdata.backend.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional(readOnly = true)
public class RoomService {

    private static final BigDecimal MAX_PRICE_FALLBACK = new BigDecimal("999999.99");

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public List<RoomDTO> getAllRooms(Boolean petFriendly, Integer minCapacity, BigDecimal maxPrice) {
        Integer safeCapacity = minCapacity == null ? 1 : minCapacity;
        BigDecimal safeMaxPrice = maxPrice == null ? MAX_PRICE_FALLBACK : maxPrice;

        validateSearchFilters(safeCapacity, safeMaxPrice);

        List<Room> rooms = petFriendly == null
                ? roomRepository.findByCapacityGreaterThanEqualAndPriceLessThanEqualOrderByRoomNumberAsc(
                        safeCapacity,
                        safeMaxPrice
                )
                : roomRepository.findByPetFriendlyAndCapacityGreaterThanEqualAndPriceLessThanEqualOrderByRoomNumberAsc(
                        petFriendly,
                        safeCapacity,
                        safeMaxPrice
                );

        return rooms.stream()
                .sorted(Comparator.comparing(Room::getRoomNumber, String.CASE_INSENSITIVE_ORDER))
                .map(RoomDTO::fromEntity)
                .toList();
    }

    public List<RoomDTO> getAllRooms(RoomFilter filter) {
        RoomFilter safeFilter = filter == null ? new RoomFilter() : filter;
        BigDecimal minPrice = safeFilter.getMinPrice() == null ? BigDecimal.ZERO : safeFilter.getMinPrice();
        BigDecimal maxPrice = safeFilter.getMaxPrice() == null ? MAX_PRICE_FALLBACK : safeFilter.getMaxPrice();
        Integer minCapacity = safeFilter.getMinCapacity() == null ? 1 : safeFilter.getMinCapacity();
        Boolean petFriendly = safeFilter.getPetFriendly();

        validateAdvancedSearchFilters(minPrice, maxPrice, minCapacity);

        return roomRepository.findAll().stream()
                .filter(room -> petFriendly == null || room.isPetFriendly() == petFriendly)
                .filter(room -> room.getPrice().compareTo(minPrice) >= 0)
                .filter(room -> room.getPrice().compareTo(maxPrice) <= 0)
                .filter(room -> room.getCapacity() >= minCapacity)
                .sorted(Comparator.comparing(Room::getRoomNumber, String.CASE_INSENSITIVE_ORDER))
                .map(RoomDTO::fromEntity)
                .toList();
    }

    public RoomDTO getRoomById(Long roomID) {
        return RoomDTO.fromEntity(findRoomById(roomID));
    }

    @Transactional
    public RoomDTO createRoom(RoomDTO roomDTO) {
        validateRoomPayload(roomDTO);

        String normalizedRoomNumber = normalizeRoomNumber(roomDTO.getRoomNumber());
        ensureRoomNumberIsAvailable(normalizedRoomNumber, null);

        Room room = new Room(
                normalizePrice(roomDTO.getPrice()),
                roomDTO.getCapacity(),
                normalizedRoomNumber,
                roomDTO.isPetFriendly()
        );

        return RoomDTO.fromEntity(roomRepository.save(room));
    }

    @Transactional
    public RoomDTO updateRoom(Long roomID, RoomDTO roomDTO) {
        validateRoomPayload(roomDTO);

        Room existingRoom = findRoomById(roomID);
        String normalizedRoomNumber = normalizeRoomNumber(roomDTO.getRoomNumber());
        ensureRoomNumberIsAvailable(normalizedRoomNumber, roomID);

        existingRoom.setPrice(normalizePrice(roomDTO.getPrice()));
        existingRoom.setCapacity(roomDTO.getCapacity());
        existingRoom.setRoomNumber(normalizedRoomNumber);
        existingRoom.setPetFriendly(roomDTO.isPetFriendly());

        return RoomDTO.fromEntity(roomRepository.save(existingRoom));
    }

    @Transactional
    public void deleteRoom(Long roomID) {
        Room room = findRoomById(roomID);
        roomRepository.delete(room);
    }

    private Room findRoomById(Long roomID) {
        return roomRepository.findById(roomID)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Room not found with id " + roomID));
    }

    private void ensureRoomNumberIsAvailable(String roomNumber, Long roomID) {
        boolean exists = roomID == null
                ? roomRepository.existsByRoomNumberIgnoreCase(roomNumber)
                : roomRepository.existsByRoomNumberIgnoreCaseAndRoomIDNot(roomNumber, roomID);

        if (exists) {
            throw new ResponseStatusException(CONFLICT, "Room number already exists: " + roomNumber);
        }
    }

    private void validateRoomPayload(RoomDTO roomDTO) {
        if (roomDTO == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Room payload is required");
        }

        if (roomDTO.getPrice() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Price is required");
        }

        if (roomDTO.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "Price must be greater than or equal to 0");
        }

        if (roomDTO.getCapacity() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Capacity is required");
        }

        if (roomDTO.getCapacity() < 1) {
            throw new ResponseStatusException(BAD_REQUEST, "Capacity must be at least 1");
        }

        if (roomDTO.getRoomNumber() == null || roomDTO.getRoomNumber().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Room number is required");
        }

        String normalizedRoomNumber = normalizeRoomNumber(roomDTO.getRoomNumber());
        if (!normalizedRoomNumber.matches("\\d+")) {
            throw new ResponseStatusException(BAD_REQUEST, "Room number must contain digits only");
        }
    }

    private void validateSearchFilters(Integer minCapacity, BigDecimal maxPrice) {
        if (minCapacity < 1) {
            throw new ResponseStatusException(BAD_REQUEST, "minCapacity must be at least 1");
        }

        if (maxPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "maxPrice must be greater than or equal to 0");
        }
    }

    private void validateAdvancedSearchFilters(BigDecimal minPrice, BigDecimal maxPrice, Integer minCapacity) {
        if (minPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "minPrice must be greater than or equal to 0");
        }

        if (maxPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(BAD_REQUEST, "maxPrice must be greater than or equal to 0");
        }

        if (minPrice.compareTo(maxPrice) > 0) {
            throw new ResponseStatusException(BAD_REQUEST, "minPrice must be less than or equal to maxPrice");
        }

        if (minCapacity < 1) {
            throw new ResponseStatusException(BAD_REQUEST, "minCapacity must be at least 1");
        }
    }

    private BigDecimal normalizePrice(BigDecimal price) {
        return price.setScale(2, RoundingMode.HALF_UP);
    }

    private String normalizeRoomNumber(String roomNumber) {
        return roomNumber.trim();
    }
}
