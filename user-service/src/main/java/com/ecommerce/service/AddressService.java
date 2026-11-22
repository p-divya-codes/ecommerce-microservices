package com.ecommerce.service;

import com.ecommerce.dto.AddressRequest;
import com.ecommerce.dto.AddressResponse;
import com.ecommerce.dto.UpdateAddressRequest;
import com.ecommerce.entity.Address;
import com.ecommerce.entity.User;
import com.ecommerce.exception.AddressNotFoundException;
import com.ecommerce.exception.UserAddressAccessDeniedException;
import com.ecommerce.exception.UserNotFoundException;
import com.ecommerce.repository.AddressRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressRepository addressRepository;

    private final UserRepository userRepository;

    public AddressResponse addAddress(Long userId,
                                                      AddressRequest addressRequest,
                                                      String loggedInEmail,
                                                      boolean isAdmin) {

        User user = getAuthorizedUser(userId, loggedInEmail, isAdmin);

        Address address = Address.builder()
                .user(user)
                .addressType(addressRequest.getAddressType())
                .addressLine1(addressRequest.getAddressLine1())
                .addressLine2(addressRequest.getAddressLine2())
                .city(addressRequest.getCity())
                .state(addressRequest.getState())
                .postalCode(addressRequest.getPostalCode())
                .country(addressRequest.getCountry())
                .build();

        return mapToResponse(addressRepository.save(address));
    }

    public List<AddressResponse> getallAddressByUserId(Long userId,
                                               String loggedInEmail,
                                               boolean isAdmin) {

        getAuthorizedUser(userId, loggedInEmail, isAdmin);

        return addressRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    public AddressResponse getAddressByAddressId(Long userId,
                                                 Long addressId,
                                                 String loggedInEmail,
                                                 boolean isAdmin) {

        getAuthorizedUser(userId, loggedInEmail, isAdmin);

        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new AddressNotFoundException("Address Not found"));

        if (!address.getUser().getId().equals(userId)) {
            throw new AddressNotFoundException("Address not found");
        }

        return mapToResponse(address);
    }

    public  AddressResponse updateAddress(Long userId,
                                          Long addressId,
                                          UpdateAddressRequest updateAddressRequest,
                                          String loggedInEmail ,
                                          boolean isAdmin) {

        getAuthorizedUser(userId, loggedInEmail, isAdmin);

        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new AddressNotFoundException("Address Not found"));

        if (!address.getUser().getId().equals(userId)) {
            throw new AddressNotFoundException("Address not found");
        }

        address.setAddressLine1(updateAddressRequest.getAddressLine1());
        address.setAddressLine2(updateAddressRequest.getAddressLine2());
        address.setCity(updateAddressRequest.getCity());
        address.setState(updateAddressRequest.getState());
        address.setPostalCode(updateAddressRequest.getPostalCode());
        address.setCountry(updateAddressRequest.getCountry());
        address.setAddressType(updateAddressRequest.getAddressType());

        Address updatedAddress = addressRepository.save(address);

        return mapToResponse(updatedAddress);
    }

    public void deleteAddress(Long userId,
                                         Long addressId,
                                         String loggedInEmail,
                                         boolean isAdmin) {

        getAuthorizedUser(userId, loggedInEmail, isAdmin);

        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new AddressNotFoundException("Address Not found"));

        if (!address.getUser().getId().equals(userId)) {
            throw new AddressNotFoundException("Address not found");
        }

        addressRepository.delete(address);
    }

    private User getAuthorizedUser(Long userId,
                                   String loggedInEmail,
                                   boolean isAdmin) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!isAdmin && !user.getEmail().equals(loggedInEmail)) {
            throw new UserAddressAccessDeniedException("You cannot access another user's addresses");
        }
        return user;
    }

    private AddressResponse mapToResponse(Address address) {
        return AddressResponse.builder()
                .id(address.getId())
                .userId(address.getUser().getId())
                .addressType(address.getAddressType())
                .addressLine1(address.getAddressLine1())
                .addressLine2(address.getAddressLine2())
                .city(address.getCity())
                .state(address.getState())
                .postalCode(address.getPostalCode())
                .country(address.getCountry())
                .createdAt(address.getCreatedAt())
                .updatedAt(address.getUpdatedAt())
                .build();
    }

}
