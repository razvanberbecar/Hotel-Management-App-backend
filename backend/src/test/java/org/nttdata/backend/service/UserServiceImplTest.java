package org.nttdata.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.nttdata.backend.dto.UserDTO;
import org.nttdata.backend.model.Role;
import org.nttdata.backend.model.User;
import org.nttdata.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
        import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;


    @Test
    void shouldSaveUser() {

        UserDTO dto = new UserDTO(null,"admin","password", Role.ADMIN,"0712345678");

        User user = new User();
        user.setUserId(1L);
        user.setUsername("admin");
        user.setPassword("password");
        user.setRole(Role.ADMIN);
        user.setPhoneNumber("0712345678");

        when(passwordEncoder.encode("password")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenReturn(user);

        Long id = userService.save(dto);

        assertEquals(1L, id);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void shouldReturnUserById() {

        User user = new User();
        user.setUserId(1L);
        user.setUsername("admin");
        user.setPassword("password");
        user.setRole(Role.ADMIN);
        user.setPhoneNumber("0712345678");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserDTO result = userService.getUserById(1L);

        assertEquals("admin", result.username());
        assertEquals(Role.ADMIN, result.role());
        verify(userRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                java.util.NoSuchElementException.class,
                () -> userService.getUserById(1L)
        );

        verify(userRepository).findById(1L);
    }

    @Test
    void shouldUpdateUser() {
        User existingUser = new User();
        existingUser.setUserId(1L);
        existingUser.setUsername("admin");
        existingUser.setPassword("oldpass");
        existingUser.setRole(Role.ADMIN);
        existingUser.setPhoneNumber("0712345678");

        User updatedUser = new User();
        updatedUser.setUserId(1L);
        updatedUser.setUsername("admin");
        updatedUser.setPassword("newpass");
        updatedUser.setRole(Role.ADMIN);
        updatedUser.setPhoneNumber("0712345678");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.encode("newpass")).thenReturn("newpass");
        when(userRepository.save(any(User.class))).thenReturn(updatedUser);

        UserDTO updateDTO = new UserDTO(1L, "admin", "newpass", Role.ADMIN, "0712345678");

        UserDTO result = userService.update(1L, updateDTO);

        assertEquals("newpass", result.password());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldDeleteUser() {
        User user = new User();
        user.setUserId(1L);
        user.setUsername("admin");
        user.setPassword("oldpass");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.delete(1L);

        verify(userRepository).delete(user);
    }

    @Test
    void shouldReturnAllUsers() {

        User user1 = new User();
        user1.setUserId(1L);
        user1.setUsername("admin");

        User user2 = new User();
        user2.setUserId(2L);
        user2.setUsername("user");

        when(userRepository.findAll()).thenReturn(List.of(user1, user2));

        List<UserDTO> result = userService.findAll();

        assertEquals(2, result.size());
        verify(userRepository).findAll();
    }
}