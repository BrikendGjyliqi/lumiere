package com.lumiere.api.lens;

import com.lumiere.api.catalog.exception.ResourceNotFoundException;
import com.lumiere.api.lens.dto.LensCoatingRequest;
import com.lumiere.api.lens.dto.LensCoatingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LensCoatingService {

    private final LensCoatingRepository lensCoatingRepository;

    @Transactional
    public LensCoatingResponse create(LensCoatingRequest request) {
        LensCoating coating = LensCoating.builder()
                .name(request.name())
                .extraPrice(request.extraPrice())
                .build();
        return toResponse(lensCoatingRepository.save(coating));
    }

    @Transactional
    public LensCoatingResponse update(UUID id, LensCoatingRequest request) {
        LensCoating coating = getOrThrow(id);
        coating.setName(request.name());
        coating.setExtraPrice(request.extraPrice());
        return toResponse(lensCoatingRepository.save(coating));
    }

    @Transactional
    public void delete(UUID id) {
        lensCoatingRepository.delete(getOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<LensCoatingResponse> listAll() {
        return lensCoatingRepository.findAllByOrderByNameAsc().stream().map(this::toResponse).toList();
    }

    private LensCoating getOrThrow(UUID id) {
        return lensCoatingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lens coating not found."));
    }

    private LensCoatingResponse toResponse(LensCoating coating) {
        return new LensCoatingResponse(coating.getId(), coating.getName(), coating.getExtraPrice());
    }
}
