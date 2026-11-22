package com.ecommerce.service;

import com.ecommerce.dto.UpdateUserRequest;
import com.ecommerce.dto.UserLookupResponse;
import com.ecommerce.dto.UserRequest;
import com.ecommerce.dto.UserResponse;
import com.ecommerce.entity.User;
import com.ecommerce.enums.Role;
import com.ecommerce.exception.UserAlreadyExistsException;
import com.ecommerce.exception.UserNotFoundException;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;


    public UserResponse createUser(UserRequest userRequest) {

        String email = userRequest.getEmail().trim().toLowerCase(Locale.ROOT);

        if(userRepository.existsByEmail(userRequest.getEmail())){
           throw  new UserAlreadyExistsException("User with this email already exists");
        }

        User user = User.builder()
                .firstName(userRequest.getFirstName().trim())
                .lastName(userRequest.getLastName().trim())
                .email(userRequest.getEmail())
                .phoneNumber(userRequest.getPhoneNumber().trim())
                .passwordHash(passwordEncoder.encode(userRequest.getPassword()))
                .role(Role.CUSTOMER)
                .build();

       User result = userRepository.save(user);

        return UserResponse.builder()
                .id(result.getId())
                .firstName(result.getFirstName())
                .lastName(result.getLastName())
                .email(result.getEmail())
                .phoneNumber(result.getPhoneNumber())
                .role(result.getRole())
                .build();
    }

    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id).orElseThrow(() ->
                new UserNotFoundException("User not found for id: "+id));

        return UserResponse.builder()
                .id(id)
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
                .build();

    }

    public UserLookupResponse getUserByEmail(String email) {

        User user = userRepository.findByEmail(email).orElseThrow(() ->
                        new UserNotFoundException("User not found with email: " +email));

        return UserLookupResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .build();
    }

    public UserResponse updateUser(Long id, UpdateUserRequest updateUserRequest, String loggedInEmail, boolean isAdmin) {

        User user = userRepository.findById(id).orElseThrow(() ->
                new UserNotFoundException("User not found for id: "+id));

        if (!isAdmin && !user.getEmail().equals(loggedInEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You cannot update another user's profile");
        }

        user.setFirstName(updateUserRequest.getFirstName());
        user.setLastName(updateUserRequest.getLastName());
        user.setPhoneNumber(updateUserRequest.getPhoneNumber());

        User updatedUser = userRepository.save(user);

        return UserResponse.builder()
                .id(updatedUser.getId())
                .firstName(updatedUser.getFirstName())
                .lastName(updatedUser.getLastName())
                .email(updatedUser.getEmail())
                .phoneNumber(updatedUser.getPhoneNumber())
                .role(updatedUser.getRole())
                .build();

    }


}
