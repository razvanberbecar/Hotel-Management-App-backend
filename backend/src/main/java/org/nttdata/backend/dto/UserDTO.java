package org.nttdata.backend.dto;

import lombok.Builder;
import org.nttdata.backend.model.Role;

@Builder
public record UserDTO (
    Long userId,
    String username,
    String password,
    Role role,
    String phoneNumber
){
}
