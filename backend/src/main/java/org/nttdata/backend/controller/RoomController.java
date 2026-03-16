package org.nttdata.backend.controller;

import java.math.BigDecimal;
import java.util.List;
import org.nttdata.backend.dto.RoomDTO;
import org.nttdata.backend.service.RoomService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public List<RoomDTO> getRooms(
            @RequestParam(required = false) Boolean petFriendly,
            @RequestParam(required = false) Integer minCapacity,
            @RequestParam(required = false) BigDecimal maxPrice
    ) {
        return roomService.getAllRooms(petFriendly, minCapacity, maxPrice);
    }

    @GetMapping("/{roomID}")
    public RoomDTO getRoomById(@PathVariable Long roomID) {
        return roomService.getRoomById(roomID);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomDTO createRoom(@RequestBody RoomDTO roomDTO) {
        return roomService.createRoom(roomDTO);
    }

    @PutMapping("/{roomID}")
    public RoomDTO updateRoom(@PathVariable Long roomID, @RequestBody RoomDTO roomDTO) {
        return roomService.updateRoom(roomID, roomDTO);
    }

    @DeleteMapping("/{roomID}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRoom(@PathVariable Long roomID) {
        roomService.deleteRoom(roomID);
    }
}
