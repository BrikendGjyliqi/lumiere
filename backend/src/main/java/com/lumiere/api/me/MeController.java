package com.lumiere.api.me;

import com.lumiere.api.auth.AuthenticatedUser;
import com.lumiere.api.auth.dto.UserSummary;
import com.lumiere.api.auth.exception.InvalidTokenException;
import com.lumiere.api.user.User;
import com.lumiere.api.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MeController {

    private final UserRepository userRepository;

    @GetMapping
    public UserSummary me(@AuthenticationPrincipal AuthenticatedUser principal) {
        User user = userRepository.findById(principal.id())
                .orElseThrow(() -> new InvalidTokenException("The authenticated user no longer exists."));

        return new UserSummary(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole().name()
        );
    }
}
