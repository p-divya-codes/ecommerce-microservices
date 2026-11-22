package com.ecommerce.controller;

import com.ecommerce.dto.UpdateUserRequest;
import com.ecommerce.dto.UserLookupResponse;
import com.ecommerce.dto.UserRequest;
import com.ecommerce.dto.UserResponse;
import org.springframework.security.core.Authentication;
import com.ecommerce.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest userRequest){
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(userRequest));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id){
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UserLookupResponse> getUserByEmail(@PathVariable String email) {
        return ResponseEntity.ok(userService.getUserByEmail(email));
    }

    @PutMapping("/{id}")
        public ResponseEntity<UserResponse> updateUser(@PathVariable Long id,
                                                       @Valid @RequestBody UpdateUserRequest updateUserRequest,
                                                       Authentication authentication){

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

            return ResponseEntity.ok(userService.updateUser(id, updateUserRequest, authentication.getName(),isAdmin));
    }


}
