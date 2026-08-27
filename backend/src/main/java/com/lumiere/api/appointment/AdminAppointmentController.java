package com.lumiere.api.appointment;

import com.lumiere.api.appointment.dto.AppointmentResponse;
import com.lumiere.api.appointment.dto.UpdateAppointmentStatusRequest;
import com.lumiere.api.auth.AuthenticatedUser;
import com.lumiere.api.catalog.dto.PagedResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.UUID;

// ADMIN-only for now, on purpose: this project only has ADMIN/CUSTOMER roles today. If an
// OPTICIAN role is added later, swapping the class-level @PreAuthorize (or adding a second
// one per method) is additive — nothing here needs restructuring for that.
@RestController
@RequestMapping("/api/admin/appointments")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminAppointmentController {

    private final AppointmentService appointmentService;

    @GetMapping
    public PagedResponse<AppointmentResponse> listAll(
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(required = false) AppointmentType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        return appointmentService.listAll(status, type, from, to, page, size);
    }

    @PatchMapping("/{id}/status")
    public AppointmentResponse updateStatus(@PathVariable UUID id, @Valid @RequestBody UpdateAppointmentStatusRequest request) {
        return appointmentService.updateStatus(id, request.status());
    }

    @DeleteMapping("/{id}")
    public AppointmentResponse cancel(@PathVariable UUID id, @AuthenticationPrincipal AuthenticatedUser principal) {
        return appointmentService.cancel(id, principal.id(), true);
    }
}
