package org.nttdata.backend.controller;

import lombok.RequiredArgsConstructor;
import org.nttdata.backend.dto.UserDTO;
import org.nttdata.backend.dto.UserMapper;
import org.nttdata.backend.model.AuthRequest;
import org.nttdata.backend.model.User;
import org.nttdata.backend.repository.UserRepository;
import org.nttdata.backend.service.JwtService;
import org.nttdata.backend.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("ping")
    public ResponseEntity<String> ping(){
        return ResponseEntity.ok("ok");
    }

    @GetMapping("all")
    public ResponseEntity<List<UserDTO>> getAllUsers(){
        return ResponseEntity.ok(userService.findAll());
    }

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id){
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PostMapping("create")
    public ResponseEntity<UserDTO> createUser(@RequestBody UserDTO userDTO){
        Long id = userService.save(userDTO);
        UserDTO newUser = userService.getUserById(id);
        return ResponseEntity.ok(newUser);
    }

    @PutMapping("update/{id}")
    public ResponseEntity<UserDTO> updateUser(@PathVariable Long id, @RequestBody UserDTO userDTO){
        return ResponseEntity.ok(userService.update(id,userDTO));
    }

    @DeleteMapping("delete/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id){
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

//    public ResponseEntity<UserDTO> updateUser(Long id, UserDTO userDTO) {
//        // 1. Fetch the existing entity from the DB (this object is "managed")
//        User existingUser = userRepository.findById(id).orElseThrow(() -> {
//            return new NoSuchElementException("user not found");
//        });
//
//        // 2. Update the fields of the MANAGED entity
//        if (userDTO.username() != null) {
//            existingUser.setUsername(userDTO.username());
//        }
//
//        if (userDTO.password() != null && !userDTO.password().isBlank()) {
//            existingUser.setPassword(passwordEncoder.encode(userDTO.password()));
//        }
//
//        if (userDTO.role() != null) {
//            existingUser.setRole(userDTO.role());
//        }
//
//        if (userDTO.phoneNumber() != null) {
//            existingUser.setPhoneNumber(userDTO.phoneNumber());
//        }
//
//        // 3. Save the managed entity (Hibernate will now perform an UPDATE)
//        User updatedUser = userRepository.save(existingUser);
//
//        UserDTO updatedUserDTO = UserMapper.mapUserToUserDTO(updatedUser);
//        return ResponseEntity.ok(updatedUserDTO);
//    }


    @PostMapping("/generateToken")
    public String authenticateAndGenerateToken(@RequestBody AuthRequest authRequest){

        Authentication authentication= authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
        );
        if(authentication.isAuthenticated()){
            return jwtService.generateToken(authRequest.getUsername());
        }else{
            throw new UsernameNotFoundException("Invalid username or password");
        }
    }

}