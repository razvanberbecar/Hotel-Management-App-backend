package org.nttdata.backend.service;
import lombok.*;
import org.nttdata.backend.dto.UserRegistrationDTO;
import org.nttdata.backend.model.Role;
import org.nttdata.backend.model.User;
import org.nttdata.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public void registerUser(UserRegistrationDTO registrationDTO){
        if (userRepository.findByUsername(registrationDTO.getUsername()).isPresent())
            throw new RuntimeException("Username already exists");
        User user= User.builder()
                .username(registrationDTO.getUsername())
                .password(passwordEncoder.encode(registrationDTO.getPassword()))
                .role(Role.USER)
                .phoneNumber(registrationDTO.getPhoneNumber())
                .build();
        userRepository.save(user);
    }
}
