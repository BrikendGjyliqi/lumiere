package com.lumiere.api.lens;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface LensRepository extends JpaRepository<Lens, UUID> {
    List<Lens> findByActiveTrueOrderByLensTypeAscBrandAsc();

    @Query("SELECT l FROM Lens l WHERE l.active = true AND ("
            + "LOWER(l.manufacturer) LIKE %:q% OR LOWER(l.brand) LIKE %:q% OR "
            + "LOWER(CAST(l.lensType AS string)) LIKE %:q% OR LOWER(l.material) LIKE %:q% OR "
            + "LOWER(l.design) LIKE %:q%) ORDER BY l.lensType ASC, l.brand ASC")
    List<Lens> search(@Param("q") String lowercaseQuery);
}
