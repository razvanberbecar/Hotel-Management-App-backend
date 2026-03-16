package org.nttdata.backend.service;

import lombok.RequiredArgsConstructor;
import org.nttdata.backend.dto.UserDTO;
import org.nttdata.backend.dto.UserMapper;
import org.nttdata.backend.model.User;
import org.nttdata.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService{
    private final UserRepository userRepository;
    private final static Logger LOGGER = LoggerFactory.getLogger(UserServiceImpl.class.getName());

    @Override
    public Long save(UserDTO userDTO){
        User user = userRepository.save(UserMapper.mapUserDTOToUser(userDTO));
        LOGGER.debug("user with id {} was inserted in db", user.getUserId());
        return user.getUserId();
    }

    @Override
    public UserDTO update(Long id, UserDTO userDTO){
        User user = UserMapper.mapUserDTOToUser(getUserById(id));

        if(userDTO.password() != null){user.setPassword(userDTO.password());}
        if(userDTO.role() != null){user.setRole(userDTO.role());}
        if(userDTO.phoneNumber() != null){user.setPhoneNumber(userDTO.phoneNumber());}

        User updatedUser = userRepository.save(user);
        LOGGER.info("user with id {} was updated successfully", id);
        return UserMapper.mapUserToUserDTO(updatedUser);
    }

    @Override
    public void delete(Long id){
        User user = UserMapper.mapUserDTOToUser(getUserById(id));
        userRepository.delete(user);
        LOGGER.info("user with id {} was deleted successfully", id);

    }

    @Override
    public List<UserDTO> findAll(){
        List<User> userList = userRepository.findAll();
        LOGGER.info("found all users in db");
        return UserMapper.mapUserListToUserDTOList(userList);
    }

    @Override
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
