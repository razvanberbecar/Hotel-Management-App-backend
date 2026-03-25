package org.nttdata.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.nttdata.backend.dto.BookingDTO;
import org.nttdata.backend.dto.RoomDTO;
import org.nttdata.backend.dto.UserDTO;
import org.nttdata.backend.filter.BookingFilter;
import org.nttdata.backend.model.Role;
import org.nttdata.backend.security.UserDetailsServiceImpl;
import org.nttdata.backend.service.BookingService;
import org.nttdata.backend.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookingController.class)
@AutoConfigureMockMvc(addFilters = false)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookingService bookingService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private BookingDTO createTestBookingDTO(Long bookingId) {
        UserDTO user = UserDTO.builder()
                .userId(1L)
                .username("testuser")
                .password("password123")
                .role(Role.USER)
                .phoneNumber("1234567890")
                .build();

        RoomDTO room = new RoomDTO(1L, new BigDecimal("100.00"), 2, "101", false);

        BookingDTO booking = new BookingDTO();
        booking.setBookingId(bookingId);
        booking.setCheckInDate(LocalDate.of(2025, 1, 10));
        booking.setCheckOutDate(LocalDate.of(2025, 1, 15));
        booking.setTotalPrice(new BigDecimal("500.00"));
        booking.setUser(user);
        booking.setRooms(List.of(room));
        booking.setRoomIds(List.of(1L));

        return booking;
    }

    private BookingDTO parseBooking(MvcResult result) throws Exception {
        return objectMapper.readValue(
                result.getResponse().getContentAsString(),
                objectMapper.getTypeFactory().constructType(BookingDTO.class)
        );
    }

    private List<BookingDTO> parseBookingList(MvcResult result) throws Exception {
        return objectMapper.readValue(
                result.getResponse().getContentAsString(),
                objectMapper.getTypeFactory().constructCollectionType(List.class, BookingDTO.class)
        );
    }

    @Test
    void getAllBookings_returnsBothBookings() throws Exception {
        BookingDTO booking1 = createTestBookingDTO(1L);
        BookingDTO booking2 = createTestBookingDTO(2L);
        when(bookingService.getAllBookings(any(BookingFilter.class))).thenReturn(List.of(booking1, booking2));

        MvcResult result = mockMvc.perform(get("/api/bookings"))
                .andExpect(status().isOk())
                .andReturn();

        List<BookingDTO> response = parseBookingList(result);
        assertEquals(2, response.size());
        assertEquals(1L, response.get(0).getBookingId());
        assertEquals(2L, response.get(1).getBookingId());
    }

    @Test
    void getAllBookings_bindsBookingFiltersFromQueryParams() throws Exception {
        BookingDTO booking = createTestBookingDTO(1L);
        when(bookingService.getAllBookings(any(BookingFilter.class))).thenReturn(List.of(booking));

        mockMvc.perform(get("/api/bookings")
                        .param("userId", "1")
                        .param("checkInFrom", "2025-01-01")
                        .param("checkOutTo", "2025-01-31"))
                .andExpect(status().isOk());

        verify(bookingService).getAllBookings(argThat(filter ->
                Long.valueOf(1L).equals(filter.getUserId())
                        && LocalDate.of(2025, 1, 1).equals(filter.getCheckInFrom())
                        && LocalDate.of(2025, 1, 31).equals(filter.getCheckOutTo())
        ));
    }

    @Test
    void createBooking_returnsCreatedBookingWithId() throws Exception {
        BookingDTO request = createTestBookingDTO(null);
        BookingDTO serviceResponse = createTestBookingDTO(1L);
        when(bookingService.createBooking(any(BookingDTO.class))).thenReturn(serviceResponse);

        MvcResult result = mockMvc.perform(post("/api/bookings")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        BookingDTO response = parseBooking(result);
        assertEquals(1L, response.getBookingId());
        assertEquals(LocalDate.of(2025, 1, 10), response.getCheckInDate());
        assertEquals(LocalDate.of(2025, 1, 15), response.getCheckOutDate());
        assertEquals(new BigDecimal("500.00"), response.getTotalPrice());
    }

    @Test
    void deleteBooking_returnsDeletedBooking() throws Exception {
        BookingDTO serviceResponse = createTestBookingDTO(1L);
        when(bookingService.delete(1L)).thenReturn(serviceResponse);

        MvcResult result = mockMvc.perform(delete("/api/bookings/1"))
                .andExpect(status().isOk())
                .andReturn();

        BookingDTO response = parseBooking(result);
        assertEquals(1L, response.getBookingId());
        assertEquals(LocalDate.of(2025, 1, 10), response.getCheckInDate());
    }

    @Test
    void updateBooking_returnsBookingWithUpdatedDates() throws Exception {
        BookingDTO request = createTestBookingDTO(1L);
        request.setCheckInDate(LocalDate.of(2025, 2, 10));
        request.setCheckOutDate(LocalDate.of(2025, 2, 15));

        BookingDTO serviceResponse = createTestBookingDTO(1L);
        serviceResponse.setCheckInDate(LocalDate.of(2025, 2, 10));
        serviceResponse.setCheckOutDate(LocalDate.of(2025, 2, 15));

        when(bookingService.update(eq(1L), any(BookingDTO.class))).thenReturn(serviceResponse);

        MvcResult result = mockMvc.perform(put("/api/bookings/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        BookingDTO response = parseBooking(result);
        assertEquals(1L, response.getBookingId());
        assertEquals(LocalDate.of(2025, 2, 10), response.getCheckInDate());
        assertEquals(LocalDate.of(2025, 2, 15), response.getCheckOutDate());
    }

    @Test
    void updateBooking_returnsBookingWithUpdatedRoom() throws Exception {
        BookingDTO request = createTestBookingDTO(1L);
        RoomDTO newRoom = new RoomDTO(2L, new BigDecimal("200.00"), 4, "202", false);
        request.setRooms(List.of(newRoom));
        request.setRoomIds(List.of(2L));

        BookingDTO serviceResponse = createTestBookingDTO(1L);
        serviceResponse.setRooms(List.of(newRoom));
        serviceResponse.setRoomIds(List.of(2L));
        serviceResponse.setTotalPrice(new BigDecimal("1000.00"));

        when(bookingService.update(eq(1L), any(BookingDTO.class))).thenReturn(serviceResponse);

        MvcResult result = mockMvc.perform(put("/api/bookings/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        BookingDTO response = parseBooking(result);
        assertEquals(1L, response.getBookingId());
        assertEquals(1, response.getRooms().size());

        RoomDTO updatedRoom = response.getRooms().get(0);
        assertEquals(2L, updatedRoom.getRoomID());
        assertEquals("202", updatedRoom.getRoomNumber());
        assertEquals(new BigDecimal("200.00"), updatedRoom.getPrice());
        assertEquals(4, updatedRoom.getCapacity());
        assertEquals(new BigDecimal("1000.00"), response.getTotalPrice());
    }
}
