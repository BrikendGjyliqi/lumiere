package com.lumiere.api.lens;

import com.lumiere.api.lens.dto.LensRequest;
import com.lumiere.api.lens.dto.LensResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/lenses")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminLensController {

    private final LensService lensService;

    @GetMapping
    public List<LensResponse> listAll() {
        return lensService.listAll();
    }

    @GetMapping("/{id}")
    public LensResponse getById(@PathVariable UUID id) {
        return lensService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LensResponse create(@Valid @RequestBody LensRequest request) {
        return lensService.create(request);
    }

    @PutMapping("/{id}")
    public LensResponse update(@PathVariable UUID id, @Valid @RequestBody LensRequest request) {
        return lensService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        lensService.delete(id);
    }

    @PostMapping("/{id}/images")
    public LensResponse uploadImages(@PathVariable UUID id, @RequestPart("files") List<MultipartFile> files) {
        return lensService.uploadImages(id, files);
    }

    @DeleteMapping("/{id}/images/{imageId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteImage(@PathVariable UUID id, @PathVariable UUID imageId) {
        lensService.deleteImage(id, imageId);
    }
}
