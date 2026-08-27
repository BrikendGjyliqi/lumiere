package com.lumiere.api.user;

import com.lumiere.api.order.CustomerOrderStats;
import com.lumiere.api.order.OrderRepository;
import com.lumiere.api.user.dto.CustomerSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    @Transactional(readOnly = true)
    public List<CustomerSummary> listCustomers() {
        List<User> customers = userRepository.findByRoleOrderByCreatedAtDesc(Role.CUSTOMER);
        if (customers.isEmpty()) {
            return List.of();
        }

        List<UUID> ids = customers.stream().map(User::getId).toList();
        Map<UUID, CustomerOrderStats> stats = orderRepository.sumStatsByUserIds(ids).stream()
                .collect(Collectors.toMap(CustomerOrderStats::getUserId, s -> s));

        return customers.stream()
                .map(user -> {
                    CustomerOrderStats stat = stats.get(user.getId());
                    return new CustomerSummary(
                            user.getId(),
                            user.getEmail(),
                            user.getFirstName(),
                            user.getLastName(),
                            user.getPhone(),
                            user.getCreatedAt(),
                            stat == null ? 0 : stat.getOrderCount(),
                            stat == null ? BigDecimal.ZERO : stat.getTotalSpent()
                    );
                })
                .toList();
    }
}
