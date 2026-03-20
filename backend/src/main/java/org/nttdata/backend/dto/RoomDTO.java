package org.nttdata.backend.dto;

import java.math.BigDecimal;
import org.nttdata.backend.model.Room;

public class RoomDTO {

    private Long roomID;
    private BigDecimal price;
    private Integer capacity;
    private String roomNumber;
    private boolean petFriendly;

    public RoomDTO() {
    }

    public RoomDTO(Long roomID, BigDecimal price, Integer capacity, String roomNumber, boolean petFriendly) {
        this.roomID = roomID;
        this.price = price;
        this.capacity = capacity;
        this.roomNumber = roomNumber;
        this.petFriendly = petFriendly;
    }

    public Room toEntity() {
        return new Room(
                this.price,
                this.capacity,
                this.roomNumber,
                this.petFriendly
        );
    }

    public static RoomDTO fromEntity(Room room) {
        return new RoomDTO(
                room.getRoomID(),
                room.getPrice(),
                room.getCapacity(),
                room.getRoomNumber(),
                room.isPetFriendly()
        );
    }

    public Long getRoomID() {
        return roomID;
    }

    public void setRoomID(Long roomID) {
        this.roomID = roomID;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public boolean isPetFriendly() {
        return petFriendly;
    }

    public void setPetFriendly(boolean petFriendly) {
        this.petFriendly = petFriendly;
    }
}
