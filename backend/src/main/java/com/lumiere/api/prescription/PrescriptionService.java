package com.lumiere.api.prescription;

import com.lumiere.api.catalog.exception.ResourceNotFoundException;
import com.lumiere.api.prescription.dto.PrescriptionCreateRequest;
import com.lumiere.api.prescription.dto.PrescriptionResponse;
import com.lumiere.api.user.User;
import com.lumiere.api.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final UserRepository userRepository;

    // Always an INSERT — there is deliberately no update() method anywhere in this service.
    // A corrected prescription is a new row, so a customer's exam history is never overwritten.
    @Transactional
    public PrescriptionResponse create(PrescriptionCreateRequest request) {
        if (!userRepository.existsById(request.customerId())) {
            throw new ResourceNotFoundException("Customer not found.");
        }

        Prescription prescription = Prescription.builder()
                .customerId(request.customerId())
                .doctorName(request.doctorName())
                .issuedAt(request.issuedAt())
                .odSph(request.odSph()).odCyl(request.odCyl()).odAxis(request.odAxis()).odAdd(request.odAdd())
                .odPd(request.odPd()).odPrism(request.odPrism()).odBase(request.odBase())
                .osSph(request.osSph()).osCyl(request.osCyl()).osAxis(request.osAxis()).osAdd(request.osAdd())
                .osPd(request.osPd()).osPrism(request.osPrism()).osBase(request.osBase())
                .binocularPd(request.binocularPd()).nearPd(request.nearPd())
                .segmentHeight(request.segmentHeight()).vertexDistance(request.vertexDistance())
                .pantoscopicAngle(request.pantoscopicAngle()).faceFormAngle(request.faceFormAngle())
                .notes(request.notes())
                .build();

        prescription = prescriptionRepository.save(prescription);
        return toResponse(prescription, userRepository.findById(request.customerId()).orElse(null));
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> listForCustomer(UUID customerId) {
        User user = userRepository.findById(customerId).orElse(null);
        return prescriptionRepository.findByCustomerIdOrderByIssuedAtDescCreatedAtDesc(customerId).stream()
                .map(p -> toResponse(p, user))
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<PrescriptionResponse> getById(UUID id) {
        return prescriptionRepository.findById(id)
                .map(p -> toResponse(p, userRepository.findById(p.getCustomerId()).orElse(null)));
    }

    @Transactional(readOnly = true)
    public Optional<PrescriptionResponse> getLatest(UUID customerId) {
        User user = userRepository.findById(customerId).orElse(null);
        return prescriptionRepository.findByCustomerIdOrderByIssuedAtDescCreatedAtDesc(customerId).stream()
                .findFirst()
                .map(p -> toResponse(p, user));
    }

    private PrescriptionResponse toResponse(Prescription p, User user) {
        return new PrescriptionResponse(
                p.getId(), p.getCustomerId(), user == null ? null : (user.getFirstName() + " " + user.getLastName()).trim(),
                p.getDoctorName(), p.getIssuedAt(),
                p.getOdSph(), p.getOdCyl(), p.getOdAxis(), p.getOdAdd(), p.getOdPd(), p.getOdPrism(), p.getOdBase(),
                p.getOsSph(), p.getOsCyl(), p.getOsAxis(), p.getOsAdd(), p.getOsPd(), p.getOsPrism(), p.getOsBase(),
                p.getBinocularPd(), p.getNearPd(), p.getSegmentHeight(), p.getVertexDistance(),
                p.getPantoscopicAngle(), p.getFaceFormAngle(),
                p.getNotes(), p.getCreatedAt()
        );
    }
}
