package org.nttdata.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.nttdata.backend.dto.RoomDTO;
import org.nttdata.backend.filter.RoomFilter;
import org.nttdata.backend.service.RoomService;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class RoomControllerTest {

    @Mock
    private RoomService roomService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new RoomController(roomService)).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void testCreateRoom() throws Exception {
        RoomDTO request = new RoomDTO(null, new BigDecimal("300.00"), 2, "101", true);
        RoomDTO response = new RoomDTO(1L, new BigDecimal("300.00"), 2, "101", true);

        when(roomService.createRoom(org.mockito.ArgumentMatchers.any(RoomDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roomID").value(1))
                .andExpect(jsonPath("$.roomNumber").value("101"))
                .andExpect(jsonPath("$.petFriendly").value(true));
    }

    @Test
    void testGetRooms() throws Exception {
        RoomDTO room = new RoomDTO(2L, new BigDecimal("250.00"), 2, "102", true);

        when(roomService.getAllRooms(any(RoomFilter.class))).thenReturn(List.of(room));

        mockMvc.perform(get("/api/rooms")
                        .param("petFriendly", "true")
                        .param("minPrice", "100")
                        .param("minCapacity", "2")
                        .param("maxPrice", "500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].roomID").value(2))
                .andExpect(jsonPath("$[0].roomNumber").value("102"));

        verify(roomService).getAllRooms(argThat(filter ->
                Boolean.TRUE.equals(filter.getPetFriendly())
                        && new BigDecimal("100").compareTo(filter.getMinPrice()) == 0
                        && new BigDecimal("500").compareTo(filter.getMaxPrice()) == 0
                        && Integer.valueOf(2).equals(filter.getMinCapacity())
        ));
    }

    @Test
    void testDeleteRoomWhenRoomDoesNotExist() throws Exception {
        doThrow(new ResponseStatusException(NOT_FOUND, "Room not found with id 99"))
                .when(roomService).deleteRoom(99L);

        mockMvc.perform(delete("/api/rooms/99"))
                .andExpect(status().isNotFound());

        verify(roomService).deleteRoom(99L);
    }
}
