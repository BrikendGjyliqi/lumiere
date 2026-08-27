package com.lumiere.api.appointment;

import com.lumiere.api.appointment.dto.AppointmentResponse;
import com.lumiere.api.catalog.dto.PagedResponse;
import com.lumiere.api.catalog.exception.ResourceNotFoundException;
import com.lumiere.api.user.User;
import com.lumiere.api.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private static final int DEFAULT_DURATION_MINUTES = 30;

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    @Value("${lumiere.appointments.business-hours-start}")
    private String businessHoursStartRaw;

    @Value("${lumiere.appointments.business-hours-end}")
    private String businessHoursEndRaw;

    @Value("${lumiere.appointments.slot-increment-minutes}")
    private int slotIncrementMinutes;

    @Value("${lumiere.appointments.working-days}")
    private String workingDaysRaw;

    private Set<DayOfWeek> workingDays() {
        return Arrays.stream(workingDaysRaw.split(","))
                .map(String::trim)
                .map(DayOfWeek::valueOf)
                .collect(Collectors.toSet());
    }

    @Transactional(readOnly = true)
    public List<OffsetDateTime> getAvailableSlots(LocalDate date) {
        if (!workingDays().contains(date.getDayOfWeek())) {
            return List.of();
        }

        ZoneId zone = ZoneId.systemDefault();
        LocalTime start = LocalTime.parse(businessHoursStartRaw);
        LocalTime end = LocalTime.parse(businessHoursEndRaw);

        List<OffsetDateTime> allSlots = new ArrayList<>();
        LocalTime cursor = start;
        while (cursor.isBefore(end)) {
            allSlots.add(date.atTime(cursor).atZone(zone).toOffsetDateTime());
            cursor = cursor.plusMinutes(slotIncrementMinutes);
        }

        List<Appointment> existing = appointmentsForDay(date, zone);
        OffsetDateTime now = OffsetDateTime.now();

        return allSlots.stream()
                .filter(slot -> slot.isAfter(now))
                .filter(slot -> existing.stream().noneMatch(a -> overlaps(slot, slotIncrementMinutes, a)))
                .toList();
    }

    @Transactional
    public AppointmentResponse book(UUID customerId, AppointmentType type, OffsetDateTime scheduledAt, Integer durationMinutes, String notes) {
        int duration = durationMinutes != null && durationMinutes > 0 ? durationMinutes : DEFAULT_DURATION_MINUTES;

        // Fast, friendly rejection for the common (non-race) case — the unique index below is
        // the actual safety net for two requests landing at the same instant.
        List<Appointment> existing = appointmentsForDay(scheduledAt.toLocalDate(), ZoneId.systemDefault());
        if (existing.stream().anyMatch(a -> overlaps(scheduledAt, duration, a))) {
            throw new SlotUnavailableException("This slot is no longer available. Please choose another time.");
        }

        Appointment appointment = Appointment.builder()
                .customerId(customerId)
                .type(type)
                .scheduledAt(scheduledAt)
                .durationMinutes(duration)
                .status(AppointmentStatus.PENDING)
                .notes(notes)
                .build();

        try {
            // save() alone defers the INSERT to transaction commit, by which point this
            // catch block has already exited — saveAndFlush forces it now, so a unique-
            // violation from a racing booking surfaces here instead of as a raw 500/conflict.
            appointment = appointmentRepository.saveAndFlush(appointment);
        } catch (DataIntegrityViolationException e) {
            throw new SlotUnavailableException("This slot is no longer available. Please choose another time.");
        }

        return toResponse(appointment);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listForCustomer(UUID customerId) {
        List<Appointment> appointments = appointmentRepository.findByCustomerIdOrderByScheduledAtDesc(customerId);
        return toResponses(appointments);
    }

    @Transactional(readOnly = true)
    public PagedResponse<AppointmentResponse> listAll(
            AppointmentStatus status, AppointmentType type, OffsetDateTime from, OffsetDateTime to, int page, int size
    ) {
        Specification<Appointment> spec = Specification.where(null);
        if (status != null) spec = spec.and(AppointmentSpecifications.status(status));
        if (type != null) spec = spec.and(AppointmentSpecifications.type(type));
        if (from != null) spec = spec.and(AppointmentSpecifications.scheduledFrom(from));
        if (to != null) spec = spec.and(AppointmentSpecifications.scheduledTo(to));

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "scheduledAt"));
        Page<Appointment> result = appointmentRepository.findAll(spec, pageable);

        return new PagedResponse<>(toResponses(result.getContent()), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    @Transactional
    public AppointmentResponse updateStatus(UUID id, AppointmentStatus newStatus) {
        Appointment appointment = getOrThrow(id);
        appointment.setStatus(newStatus);
        appointment = appointmentRepository.save(appointment);
        return toResponse(appointment);
    }

    @Transactional
    public AppointmentResponse cancel(UUID id, UUID byUserId, boolean isAdmin) {
        Appointment appointment = getOrThrow(id);

        if (!isAdmin && !appointment.getCustomerId().equals(byUserId)) {
            throw new ResourceNotFoundException("Appointment not found.");
        }
        if (!isAdmin && appointment.getStatus() != AppointmentStatus.PENDING && appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new SlotUnavailableException("Only pending or confirmed appointments can be cancelled.");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment = appointmentRepository.save(appointment);
        return toResponse(appointment);
    }

    private List<Appointment> appointmentsForDay(LocalDate date, ZoneId zone) {
        OffsetDateTime dayStart = date.atStartOfDay(zone).toOffsetDateTime();
        OffsetDateTime dayEnd = dayStart.plusDays(1);
        return appointmentRepository.findByScheduledAtBetweenAndStatusNot(dayStart, dayEnd, AppointmentStatus.CANCELLED);
    }

    private boolean overlaps(OffsetDateTime slotStart, int slotDurationMinutes, Appointment existing) {
        OffsetDateTime slotEnd = slotStart.plusMinutes(slotDurationMinutes);
        OffsetDateTime existingStart = existing.getScheduledAt();
        OffsetDateTime existingEnd = existingStart.plusMinutes(existing.getDurationMinutes());
        return slotStart.isBefore(existingEnd) && existingStart.isBefore(slotEnd);
    }

    private Appointment getOrThrow(UUID id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found."));
    }

    private List<AppointmentResponse> toResponses(List<Appointment> appointments) {
        Map<UUID, User> users = userRepository.findAllById(
                appointments.stream().map(Appointment::getCustomerId).distinct().toList()
        ).stream().collect(Collectors.toMap(User::getId, u -> u));

        return appointments.stream().map(a -> toResponse(a, users.get(a.getCustomerId()))).toList();
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        User user = userRepository.findById(appointment.getCustomerId()).orElse(null);
        return toResponse(appointment, user);
    }

    private AppointmentResponse toResponse(Appointment appointment, User user) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getCustomerId(),
                user == null ? null : (user.getFirstName() + " " + user.getLastName()).trim(),
                user == null ? null : user.getEmail(),
                appointment.getType().name(),
                appointment.getScheduledAt(),
                appointment.getDurationMinutes(),
                appointment.getStatus().name(),
                appointment.getNotes(),
                appointment.getCreatedAt()
        );
    }
}
