package org.nttdata.backend.dto;


import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
public class BookingDTO {
    private Long bookingId;
    private List<RoomDTO> rooms;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private UserDTO user;
    private BigDecimal totalPrice;

    private List<Long> roomIds = new ArrayList<>();

    public List<Long> getRoomIds() {
        return roomIds == null ? List.of() : roomIds;
    }
}
