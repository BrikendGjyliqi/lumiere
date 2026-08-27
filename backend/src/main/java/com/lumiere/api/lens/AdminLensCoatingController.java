package com.lumiere.api.lens;

import com.lumiere.api.lens.dto.LensCoatingRequest;
import com.lumiere.api.lens.dto.LensCoatingResponse;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/lens-coatings")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminLensCoatingController {

    private final LensCoatingService lensCoatingService;

    @GetMapping
    public List<LensCoatingResponse> listAll() {
        return lensCoatingService.listAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LensCoatingResponse create(@Valid @RequestBody LensCoatingRequest request) {
        return lensCoatingService.create(request);
    }

    @PutMapping("/{id}")
    public LensCoatingResponse update(@PathVariable UUID id, @Valid @RequestBody LensCoatingRequest request) {
        return lensCoatingService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        lensCoatingService.delete(id);
    }
}
