package com.lumiere.api.appointment;

import com.lumiere.api.appointment.dto.AppointmentResponse;
import com.lumiere.api.appointment.dto.BookAppointmentRequest;
import com.lumiere.api.auth.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @GetMapping("/available-slots")
    public List<OffsetDateTime> availableSlots(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return appointmentService.getAvailableSlots(date);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse book(@Valid @RequestBody BookAppointmentRequest request, @AuthenticationPrincipal AuthenticatedUser principal) {
        return appointmentService.book(principal.id(), request.type(), request.scheduledAt(), request.durationMinutes(), request.notes());
    }

    @GetMapping
    public List<AppointmentResponse> myAppointments(@AuthenticationPrincipal AuthenticatedUser principal) {
        return appointmentService.listForCustomer(principal.id());
    }

    @DeleteMapping("/{id}")
    public AppointmentResponse cancel(@PathVariable UUID id, @AuthenticationPrincipal AuthenticatedUser principal) {
        return appointmentService.cancel(id, principal.id(), false);
    }
}
