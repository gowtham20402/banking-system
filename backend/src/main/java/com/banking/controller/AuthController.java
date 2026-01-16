package com.banking.controller;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.banking.dto.RegisterRequest;
import com.banking.entity.User;
import com.banking.service.UserService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String createBasicToken(String username, String password) {
        String value = username + ":" + password;
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    @PostMapping("/register")
public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
    try {
        String accountType = request.getAccountType();

        if (accountType == null ||
           (!"SELF".equals(accountType) && !"JOINT".equals(accountType))) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Account type must be SELF or JOINT"));
        }

        if ("JOINT".equals(accountType)) {
            if (request.getJointHolders() == null || request.getJointHolders().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Joint account requires at least one joint holder"));
            }
            if (request.getJointHolders().size() > 2) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Maximum 2 joint holders allowed"));
            }
        }

        User user = userService.registerCustomerWithDetails(
                request.getUsername(),
                request.getPassword(),
                request.getEmail(),
                request.getPhone(),
                request.getAddress(),
                request.getCity(),
                request.getState(),
                request.getZipCode(),
                request.getDateOfBirth(),
                accountType,
                request.getJointHolders()
        );

        // SAME old Basic token logic
        String token = createBasicToken(
                user.getUsername(),
                request.getPassword()
        );

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("role", user.getRole());
        response.put("username", user.getUsername());

        return ResponseEntity.ok(response);

    } catch (RuntimeException e) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(e.getMessage()));
    }
}


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, Object> request) {
        String username = (String) request.get("username");
        String password = (String) request.get("password");

        User user = userService.findByUsername(username)
            .orElse(null);

        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Invalid username or password"));
        }

        String token = createBasicToken(user.getUsername(), password);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("role", user.getRole());
        response.put("username", user.getUsername());
        return ResponseEntity.ok(response);
    }

    // Inner class for error response
    public static class ErrorResponse {
        private String message;

        public ErrorResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}

