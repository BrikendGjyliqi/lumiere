package com.lumiere.api.lens;

import com.lumiere.api.catalog.exception.ResourceNotFoundException;
import com.lumiere.api.lens.dto.LensImageSummary;
import com.lumiere.api.lens.dto.LensPublicResponse;
import com.lumiere.api.lens.dto.LensRequest;
import com.lumiere.api.lens.dto.LensResponse;
import com.lumiere.api.storage.FileStorageService;
import com.lumiere.api.storage.UnsupportedFileTypeException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LensService {

    private static final int MAX_IMAGES_PER_LENS = 6;

    private final LensRepository lensRepository;
    private final FileStorageService fileStorageService;

    @Transactional
    public LensResponse create(LensRequest request) {
        Lens lens = Lens.builder()
                .manufacturer(request.manufacturer())
                .brand(request.brand())
                .lensType(request.lensType())
                .material(request.material())
                .design(request.design())
                .diameter(request.diameter())
                .baseCurve(request.baseCurve())
                .purchasePrice(request.purchasePrice())
                .sellingPrice(request.sellingPrice())
                .supplierId(request.supplierId())
                .active(request.active() == null || request.active())
                .build();
        return toResponse(lensRepository.save(lens));
    }

    @Transactional
    public LensResponse update(UUID id, LensRequest request) {
        Lens lens = getOrThrow(id);
        lens.setManufacturer(request.manufacturer());
        lens.setBrand(request.brand());
        lens.setLensType(request.lensType());
        lens.setMaterial(request.material());
        lens.setDesign(request.design());
        lens.setDiameter(request.diameter());
        lens.setBaseCurve(request.baseCurve());
        lens.setPurchasePrice(request.purchasePrice());
        lens.setSellingPrice(request.sellingPrice());
        lens.setSupplierId(request.supplierId());
        if (request.active() != null) {
            lens.setActive(request.active());
        }
        return toResponse(lensRepository.save(lens));
    }

    @Transactional
    public void delete(UUID id) {
        Lens lens = getOrThrow(id);
        // Soft delete: an optical order may already reference this lens, so removing the
        // row outright would break that order's history. Deactivating keeps it out of new
        // selections while leaving past orders intact.
        lens.setActive(false);
        lensRepository.save(lens);
    }

    @Transactional(readOnly = true)
    public LensResponse getById(UUID id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<LensResponse> listAll() {
        return lensRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<LensResponse> listActive() {
        return lensRepository.findByActiveTrueOrderByLensTypeAscBrandAsc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<LensPublicResponse> listPublic(String q) {
        List<Lens> lenses = (q == null || q.isBlank())
                ? lensRepository.findByActiveTrueOrderByLensTypeAscBrandAsc()
                : lensRepository.search(q.toLowerCase());
        return lenses.stream().map(this::toPublicResponse).toList();
    }

    @Transactional(readOnly = true)
    public LensPublicResponse getPublicById(UUID id) {
        Lens lens = getOrThrow(id);
        if (!lens.isActive()) {
            throw new ResourceNotFoundException("Lens not found.");
        }
        return toPublicResponse(lens);
    }

    @Transactional
    public LensResponse uploadImages(UUID lensId, List<MultipartFile> files) {
        Lens lens = getOrThrow(lensId);

        if (lens.getImages().size() + files.size() > MAX_IMAGES_PER_LENS) {
            throw new UnsupportedFileTypeException(
                    "A lens may have at most " + MAX_IMAGES_PER_LENS + " images.");
        }

        int nextSortOrder = lens.getImages().size();
        for (MultipartFile file : files) {
            String url = fileStorageService.store(file);
            lens.addImage(LensImage.builder()
                    .url(url)
                    .sortOrder(nextSortOrder++)
                    .build());
        }

        lens = lensRepository.save(lens);
        return toResponse(lens);
    }

    @Transactional
    public void deleteImage(UUID lensId, UUID imageId) {
        Lens lens = getOrThrow(lensId);
        LensImage image = lens.getImages().stream()
                .filter(img -> img.getId().equals(imageId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Image not found."));

        lens.removeImage(image);
        fileStorageService.delete(image.getUrl());
        lensRepository.save(lens);
    }

    Lens getOrThrow(UUID id) {
        return lensRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lens not found."));
    }

    private LensResponse toResponse(Lens lens) {
        return new LensResponse(
                lens.getId(), lens.getManufacturer(), lens.getBrand(), lens.getLensType().name(),
                lens.getMaterial(), lens.getDesign(), lens.getDiameter(), lens.getBaseCurve(),
                lens.getPurchasePrice(), lens.getSellingPrice(), lens.getSupplierId(),
                lens.isActive(), lens.getCreatedAt(), toImageSummaries(lens)
        );
    }

    private LensPublicResponse toPublicResponse(Lens lens) {
        return new LensPublicResponse(
                lens.getId(), lens.getManufacturer(), lens.getBrand(), lens.getLensType().name(),
                lens.getMaterial(), lens.getDesign(), lens.getDiameter(), lens.getBaseCurve(),
                lens.getSellingPrice(), toImageSummaries(lens)
        );
    }

    private List<LensImageSummary> toImageSummaries(Lens lens) {
        return lens.getImages().stream()
                .map(img -> new LensImageSummary(img.getId(), toAbsoluteUrl(img.getUrl())))
                .toList();
    }

    private String toAbsoluteUrl(String relativeUrl) {
        if (relativeUrl == null) {
            return null;
        }
        return ServletUriComponentsBuilder.fromCurrentContextPath().path(relativeUrl).toUriString();
    }
}
