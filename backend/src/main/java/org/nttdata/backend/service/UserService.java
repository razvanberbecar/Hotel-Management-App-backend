package org.nttdata.backend.service;

import lombok.RequiredArgsConstructor;
import org.nttdata.backend.dto.UserDTO;
import org.nttdata.backend.dto.UserMapper;
import org.nttdata.backend.model.User;
import org.nttdata.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final static Logger LOGGER = LoggerFactory.getLogger(UserService.class.getName());
    private final PasswordEncoder passwordEncoder;

    public Long save(UserDTO userDTO){
        User user = UserMapper.mapUserDTOToUser(userDTO);
        user.setPassword(Objects.requireNonNull(passwordEncoder.encode(user.getPassword())));
        User userSaved = userRepository.save(user);
        LOGGER.debug("user with id {} was inserted in db", user.getUserId());
        return userSaved.getUserId();
    }

    public UserDTO update(Long id, UserDTO userDTO) {
        User existingUser = userRepository.findById(id).orElseThrow(() -> {
            LOGGER.error("user with id {} was not found", id);
            return new NoSuchElementException("user not found");
        });

        if (userDTO.username() != null) {
            existingUser.setUsername(userDTO.username());
        }

        if (userDTO.password() != null && !userDTO.password().isBlank()) {
            existingUser.setPassword(passwordEncoder.encode(userDTO.password()));
        }

        if (userDTO.role() != null) {
            existingUser.setRole(userDTO.role());
        }

        if (userDTO.phoneNumber() != null) {
            existingUser.setPhoneNumber(userDTO.phoneNumber());
        }

        User updatedUser = userRepository.save(existingUser);

        LOGGER.info("user with id {} was updated successfully", id);
        return UserMapper.mapUserToUserDTO(updatedUser);
    }

    public void delete(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> {
            LOGGER.error("user with id {} was not found", id);
            return new NoSuchElementException("user not found");
        });
        userRepository.delete(user);
        LOGGER.info("user with id {} was deleted successfully", id);
    }

    public List<UserDTO> findAll(){
        List<User> userList = userRepository.findAll();
        LOGGER.info("found all users in db");
        return UserMapper.mapUserListToUserDTOList(userList);
    }

    public UserDTO getUserById(Long id){
        User user = userRepository.findById(id).orElse(null);
        if (user == null){
            LOGGER.error("user with id {} was not found", id);
            throw new NoSuchElementException(User.class.getSimpleName() + " with id " + id + " was not found");
        }
        LOGGER.info("found user with id {} ", id);
        return UserMapper.mapUserToUserDTO(user);
    }
}
