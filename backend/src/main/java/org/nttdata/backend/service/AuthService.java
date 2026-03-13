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
        User user=new User();
        user.setUsername(registrationDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registrationDTO.getPassword()));
        user.setPhoneNumber(registrationDTO.getPhoneNumber());
        user.setRole(Role.USER);
        userRepository.save(user);
    }
}
