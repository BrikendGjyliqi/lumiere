package com.lumiere.api.lens;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LensCoatingRepository extends JpaRepository<LensCoating, UUID> {
    List<LensCoating> findAllByOrderByNameAsc();
}
