package org.nttdata.backend.service;

import org.nttdata.backend.dto.UserDTO;

import java.util.List;

public interface UserService {
     Long save(UserDTO userDTO);
     UserDTO update(Long id, UserDTO userDTO);

     void delete(Long id);

     List<UserDTO> findAll();

     UserDTO getUserById(Long id);
}
