package com.ecommerce.controller;

import com.ecommerce.dto.AddressRequest;
import com.ecommerce.dto.AddressResponse;
import com.ecommerce.dto.UpdateAddressRequest;
import com.ecommerce.dto.UpdateUserRequest;
import com.ecommerce.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users/{userId}/addresses")
public class AddressController {

    private final AddressService addressService;


    @PostMapping
    public ResponseEntity<AddressResponse> addAddress(@PathVariable Long userId,
                                                      @Valid @RequestBody AddressRequest addressRequest,
                                                      Authentication authentication){

        return ResponseEntity.status(HttpStatus.CREATED).body(addressService.addAddress(
                userId, addressRequest, authentication.getName(), isAdmin(authentication)));
    }

    @GetMapping
    public ResponseEntity<List<AddressResponse>> getallAddressByUserId(@PathVariable Long userId,
                                                               Authentication authentication){

        return ResponseEntity.ok(addressService
                .getallAddressByUserId(userId,
                        authentication.getName(),
                        isAdmin(authentication)));
    }

    @GetMapping("/{addressId}")
    public ResponseEntity<AddressResponse> getAddressByAddressId(@PathVariable Long userId,
                                                                 @PathVariable Long addressId,
                                                                 Authentication authentication){

        return ResponseEntity.ok(addressService.getAddressByAddressId(userId, addressId,
                authentication.getName(), isAdmin(authentication)));
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<AddressResponse> updateAddress(@PathVariable Long userId,
                                                         @PathVariable Long addressId,
                                                         @Valid @RequestBody UpdateAddressRequest updateAddressRequest,
                                                         Authentication authentication){
        return ResponseEntity.ok(addressService.updateAddress(userId, addressId, updateAddressRequest,
                authentication.getName(), isAdmin(authentication)));
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(@PathVariable Long userId,
                                              @PathVariable Long addressId,
                                              Authentication authentication){

        addressService.deleteAddress(userId, addressId,
                authentication.getName(), isAdmin(authentication));

        return ResponseEntity.noContent().build();
    }

    private boolean isAdmin(Authentication authentication){

      return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority
                        .equals("ROLE_ADMIN"));
    }

}
