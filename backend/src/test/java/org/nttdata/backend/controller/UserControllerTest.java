package org.nttdata.backend.controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.nttdata.backend.dto.UserDTO;
import org.nttdata.backend.model.Role;
import org.nttdata.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldReturnUserById() throws Exception {

        UserDTO dto = new UserDTO(
                1L,
                "admin",
                "password123",
                Role.ADMIN,
                "0712345678"
        );

        when(userService.getUserById(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void shouldCreateUser() throws Exception {

        UserDTO dto = new UserDTO(
                null,
                "admin",
                "password123",
                Role.ADMIN,
                "0712345678"
        );

        //daca save(dto) este apelata → returneaza 1
        when(userService.save(dto)).thenReturn(1L);
        when(userService.getUserById(1L)).thenReturn(
                new UserDTO(1L,"admin", "password123",Role.ADMIN,"0712345678")
        );

        mockMvc.perform(post("/api/users/create")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void shouldUpdateUser() throws Exception {

        UserDTO dto = new UserDTO(
                1L,
                "admin",
                "password123",
                Role.ADMIN,
                "0712345678"
        );

        when(userService.update(1L, dto)).thenReturn(dto);

        mockMvc.perform(put("/api/users/update/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"));
    }

    @Test
    void shouldDeleteUser() throws Exception {

        mockMvc.perform(delete("/api/users/delete/1"))
                .andExpect(status().isNoContent());
    }

}
