package org.nttdata.backend.service;

import org.nttdata.backend.dto.UserDTO;
import org.nttdata.backend.dto.UserMapper;
import org.nttdata.backend.model.User;

import java.util.List;
import java.util.NoSuchElementException;

public interface UserService {
     Long save(UserDTO userDTO);
     UserDTO update(Long id, UserDTO userDTO);

     void delete(Long id);

     List<UserDTO> findAll();

     UserDTO getUserById(Long id);
}
