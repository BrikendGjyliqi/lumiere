package com.lumiere.api.lens;

import com.lumiere.api.lens.dto.LensPublicResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/lenses")
@RequiredArgsConstructor
public class LensController {

    private final LensService lensService;

    @GetMapping
    public List<LensPublicResponse> list(@RequestParam(required = false) String q) {
        return lensService.listPublic(q);
    }

    @GetMapping("/{id}")
    public LensPublicResponse getById(@PathVariable UUID id) {
        return lensService.getPublicById(id);
    }
}
