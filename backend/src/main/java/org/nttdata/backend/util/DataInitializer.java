package org.nttdata.backend.util;

import lombok.RequiredArgsConstructor;
import org.nttdata.backend.model.Role;
import org.nttdata.backend.model.User;
import org.nttdata.backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args){
        createAdmin("admin", "admin", "0000000000");
    }

    private void createAdmin(String username, String password, String phoneNumber){
        if (userRepository.findByUsername(username).isEmpty()){
            User user =new User();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(password));
            user.setPhoneNumber(phoneNumber);
            user.setRole(Role.ADMIN);
            userRepository.save(user);
            System.out.println("Admin created successfully");
        }

    }
}
