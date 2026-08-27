package com.lumiere.api.catalog;

import com.lumiere.api.catalog.dto.BrandRequest;
import com.lumiere.api.catalog.dto.BrandResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/brands")
@RequiredArgsConstructor
public class BrandController {

    private final BrandRepository brandRepository;

    @GetMapping
    public List<BrandResponse> list() {
        return brandRepository.findAll().stream()
                .map(b -> new BrandResponse(b.getId(), b.getName()))
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public BrandResponse create(@Valid @RequestBody BrandRequest request) {
        if (brandRepository.existsByNameIgnoreCase(request.name())) {
            return brandRepository.findByNameIgnoreCase(request.name())
                    .map(b -> new BrandResponse(b.getId(), b.getName()))
                    .orElseThrow();
        }
        Brand brand = Brand.builder().name(request.name()).build();
        brand = brandRepository.save(brand);
        return new BrandResponse(brand.getId(), brand.getName());
    }
}
