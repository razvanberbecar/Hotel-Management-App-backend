package org.nttdata.backend.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.nttdata.backend.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Long> {

    Optional<Room> findByRoomNumberIgnoreCase(String roomNumber);

    boolean existsByRoomNumberIgnoreCase(String roomNumber);

    boolean existsByRoomNumberIgnoreCaseAndRoomIDNot(String roomNumber, Long roomID);

    List<Room> findByPetFriendlyAndCapacityGreaterThanEqualAndPriceLessThanEqualOrderByRoomNumberAsc(
            boolean petFriendly,
            Integer capacity,
            BigDecimal price
    );

    List<Room> findByCapacityGreaterThanEqualAndPriceLessThanEqualOrderByRoomNumberAsc(
            Integer capacity,
            BigDecimal price
    );
}
