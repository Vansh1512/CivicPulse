
package com.civicpulse.user;

import com.civicpulse.auth.dto.CreateEmployeeRequest;
import com.civicpulse.user.dto.UserResponse;
import com.civicpulse.user.entity.*;
import com.civicpulse.user.repository.UserRepository;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public UserController(UserRepository u, PasswordEncoder e) {
        users = u;
        encoder = e;
    }

    @PostMapping("/employees")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(
            @Valid @RequestBody CreateEmployeeRequest r,
            @AuthenticationPrincipal User actor) {

        Role target = actor.getRole() == Role.MUNICIPAL_ADMIN
                ? Role.DEPARTMENT_OFFICER
                : actor.getRole() == Role.DEPARTMENT_OFFICER
                ? Role.FIELD_WORKER
                : null;

        if (target == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only municipal administrators and department officers can create employee accounts."
            );
        }

        if (users.existsByEmailIgnoreCase(r.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists."
            );
        }

        if (actor.getRole() == Role.DEPARTMENT_OFFICER
                && !java.util.Objects.equals(
                actor.getDepartmentName(),
                r.departmentName())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can create workers only for your own department."
            );
        }

        User u = users.save(
                new User(
                        r.fullName().trim(),
                        r.email().trim().toLowerCase(),
                        r.phone().trim(),
                        encoder.encode(r.temporaryPassword()),
                        target,
                        r.departmentName().trim(),
                        actor
                )
        );

        return UserResponse.from(u);
    }

    @GetMapping("/me")
    public UserResponse me(
            @AuthenticationPrincipal User actor) {

        return UserResponse.from(actor);
    }

    @GetMapping("/employees")
    public List<UserResponse> employees(
            @AuthenticationPrincipal User actor) {

        if (actor.getRole() != Role.MUNICIPAL_ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Administrator access required."
            );
        }

        return users.findAll()
                .stream()
                .filter(u -> u.getRole() != Role.CITIZEN)
                .map(UserResponse::from)
                .toList();
    }
}
