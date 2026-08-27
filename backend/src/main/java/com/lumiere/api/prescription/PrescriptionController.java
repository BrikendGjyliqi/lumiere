package com.lumiere.api.prescription;

import com.lumiere.api.auth.AuthenticatedUser;
import com.lumiere.api.prescription.dto.PrescriptionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Read-only for customers by design — prescriptions are entered by staff only. There is no
// create/update endpoint under this path, and PrescriptionService has no update() at all.
@RestController
@RequestMapping("/api/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    @GetMapping("/mine")
    public List<PrescriptionResponse> mine(@AuthenticationPrincipal AuthenticatedUser principal) {
        return prescriptionService.listForCustomer(principal.id());
    }
}
