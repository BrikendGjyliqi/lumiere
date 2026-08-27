package com.lumiere.api.user;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<User> findByEmailContainingIgnoreCase(String email);

    List<User> findByRoleOrderByCreatedAtDesc(Role role);

    long countByRole(Role role);

    @Query("SELECT COUNT(u) FROM User u WHERE u.role = com.lumiere.api.user.Role.CUSTOMER " +
            "AND u.createdAt >= :from AND u.createdAt < :to")
    long countNewCustomers(@Param("from") OffsetDateTime from, @Param("to") OffsetDateTime to);

    // "Returning" = has more than one order ever, and at least one of those orders falls in range.
    @Query(value = "SELECT COUNT(DISTINCT o.user_id) FROM orders o " +
            "WHERE o.created_at >= :from AND o.created_at < :to " +
            "AND o.user_id IN (SELECT o2.user_id FROM orders o2 GROUP BY o2.user_id HAVING COUNT(*) > 1)",
            nativeQuery = true)
    long countReturningCustomers(@Param("from") OffsetDateTime from, @Param("to") OffsetDateTime to);
}
