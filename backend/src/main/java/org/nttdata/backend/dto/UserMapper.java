package org.nttdata.backend.dto;

import org.nttdata.backend.model.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserMapper {

    public static UserDTO mapUserToUserDTO(User user){
        return UserDTO.builder().
                userId(user.getUserId()).
                username(user.getUsername()).
                password(user.getPassword()).
                role(user.getRole()).
                phoneNumber(user.getPhoneNumber()).
                build();
    }

    public static User mapUserDTOToUser(UserDTO userDTO){
        return User.builder().
                //userId(userDTO.userId()).
                username(userDTO.username()).
                password(userDTO.password()).
                role(userDTO.role()).
                phoneNumber(userDTO.phoneNumber()).
                build();
    }

    public static List<UserDTO> mapUserListToUserDTOList(List<User> userList){
        return userList.stream().map(UserMapper::mapUserToUserDTO).toList();
    }
}
