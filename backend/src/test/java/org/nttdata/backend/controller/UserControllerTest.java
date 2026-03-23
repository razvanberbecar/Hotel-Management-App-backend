package org.nttdata.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.nttdata.backend.dto.UserDTO;
import org.nttdata.backend.model.Role;
import org.nttdata.backend.repository.UserRepository;
import org.nttdata.backend.service.JwtService;
import org.nttdata.backend.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private UserController userController;

    @Test
    void shouldReturnUserById() {
        UserDTO dto = new UserDTO(1L, "admin", "password123", Role.ADMIN, "0712345678");
        when(userService.getUserById(1L)).thenReturn(dto);

        ResponseEntity<UserDTO> response = userController.getUserById(1L);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("admin", response.getBody().username());
        assertEquals(Role.ADMIN, response.getBody().role());
    }

    @Test
    void shouldCreateUser() {
        UserDTO dto = new UserDTO(null, "admin", "password123", Role.ADMIN, "0712345678");
        UserDTO savedDto = new UserDTO(1L, "admin", "password123", Role.ADMIN, "0712345678");

        when(userService.save(dto)).thenReturn(1L);
        when(userService.getUserById(1L)).thenReturn(savedDto);

        ResponseEntity<UserDTO> response = userController.createUser(dto);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(Role.ADMIN, response.getBody().role());
    }

    @Test
    void shouldUpdateUser() {
        UserDTO dto = new UserDTO(1L, "admin", "password123", Role.ADMIN, "0712345678");
        when(userService.update(1L, dto)).thenReturn(dto);

        ResponseEntity<UserDTO> response = userController.updateUser(1L, dto);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("admin", response.getBody().username());
    }

    @Test
    void shouldDeleteUser() {
        doNothing().when(userService).delete(1L);

        ResponseEntity<?> response = userController.deleteUser(1L);

        assertEquals(204, response.getStatusCode().value());
        verify(userService, times(1)).delete(1L);
    }
}