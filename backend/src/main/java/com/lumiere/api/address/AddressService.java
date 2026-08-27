package com.lumiere.api.address;

import com.lumiere.api.address.dto.AddressRequest;
import com.lumiere.api.address.dto.AddressResponse;
import com.lumiere.api.catalog.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressRepository addressRepository;

    @Transactional(readOnly = true)
    public List<AddressResponse> listMine(UUID userId) {
        return addressRepository.findByUserIdOrderByIsDefaultDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AddressResponse create(UUID userId, AddressRequest request) {
        if (Boolean.TRUE.equals(request.isDefault())) {
            clearExistingDefault(userId);
        }
        Address address = Address.builder()
                .userId(userId)
                .label(request.label())
                .fullName(request.fullName())
                .phone(request.phone())
                .street(request.street())
                .city(request.city())
                .postalCode(request.postalCode())
                .country(request.country())
                .isDefault(Boolean.TRUE.equals(request.isDefault()))
                .build();
        address = addressRepository.save(address);
        return toResponse(address);
    }

    @Transactional
    public AddressResponse update(UUID userId, UUID addressId, AddressRequest request) {
        Address address = getOwnedOrThrow(userId, addressId);
        if (Boolean.TRUE.equals(request.isDefault()) && !address.isDefault()) {
            clearExistingDefault(userId);
        }
        address.setLabel(request.label());
        address.setFullName(request.fullName());
        address.setPhone(request.phone());
        address.setStreet(request.street());
        address.setCity(request.city());
        address.setPostalCode(request.postalCode());
        address.setCountry(request.country());
        address.setDefault(Boolean.TRUE.equals(request.isDefault()));
        address = addressRepository.save(address);
        return toResponse(address);
    }

    @Transactional
    public void delete(UUID userId, UUID addressId) {
        Address address = getOwnedOrThrow(userId, addressId);
        addressRepository.delete(address);
    }

    // Public so OrderService can validate/resolve a shipping address by id + owner at checkout.
    public Address getOwnedOrThrow(UUID userId, UUID addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found."));
        if (!userId.equals(address.getUserId())) {
            throw new ResourceNotFoundException("Address not found.");
        }
        return address;
    }

    // No ownership check — for OrderService to embed the shipping address on an order response,
    // where admins legitimately need to see any customer's address for orders they didn't place.
    public AddressResponse findByIdForDisplay(UUID addressId) {
        return addressRepository.findById(addressId).map(this::toResponse).orElse(null);
    }

    private void clearExistingDefault(UUID userId) {
        for (Address existing : addressRepository.findByUserIdOrderByIsDefaultDesc(userId)) {
            if (existing.isDefault()) {
                existing.setDefault(false);
                addressRepository.save(existing);
            }
        }
    }

    private AddressResponse toResponse(Address address) {
        return new AddressResponse(
                address.getId(), address.getLabel(), address.getFullName(), address.getPhone(),
                address.getStreet(), address.getCity(), address.getPostalCode(), address.getCountry(),
                address.isDefault()
        );
    }
}
