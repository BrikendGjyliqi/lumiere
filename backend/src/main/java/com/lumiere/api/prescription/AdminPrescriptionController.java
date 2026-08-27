package com.lumiere.api.prescription;

import com.lumiere.api.prescription.dto.PrescriptionCreateRequest;
import com.lumiere.api.prescription.dto.PrescriptionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

// ADMIN-only for now — this codebase only has ADMIN/CUSTOMER roles. When an OPTICIAN role
// is introduced, changing the @PreAuthorize here (or adding a second annotation) is additive;
// nothing about PrescriptionService or these endpoints needs to change shape for that.
@RestController
@RequestMapping("/api/admin/prescriptions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminPrescriptionController {

    private final PrescriptionService prescriptionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PrescriptionResponse create(@Valid @RequestBody PrescriptionCreateRequest request) {
        return prescriptionService.create(request);
    }

    @GetMapping("/customer/{customerId}")
    public List<PrescriptionResponse> history(@PathVariable UUID customerId) {
        return prescriptionService.listForCustomer(customerId);
    }
}
