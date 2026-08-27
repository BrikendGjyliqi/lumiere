package com.lumiere.api.address;

import com.lumiere.api.auth.AuthenticatedUser;
import com.lumiere.api.address.dto.AddressRequest;
import com.lumiere.api.address.dto.AddressResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping
    public List<AddressResponse> listMine(@AuthenticationPrincipal AuthenticatedUser principal) {
        return addressService.listMine(principal.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AddressResponse create(@Valid @RequestBody AddressRequest request, @AuthenticationPrincipal AuthenticatedUser principal) {
        return addressService.create(principal.id(), request);
    }

    @PutMapping("/{id}")
    public AddressResponse update(
            @PathVariable UUID id, @Valid @RequestBody AddressRequest request,
            @AuthenticationPrincipal AuthenticatedUser principal
    ) {
        return addressService.update(principal.id(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id, @AuthenticationPrincipal AuthenticatedUser principal) {
        addressService.delete(principal.id(), id);
    }
}
