package com.banking.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.banking.entity.Account;
import com.banking.entity.User;
import com.banking.service.AccountService;
import com.banking.service.UserService;

@RestController
@RequestMapping("/api/customer")
@CrossOrigin(origins = "http://localhost:4200")
public class UpdateContactController {

    @Autowired
    private UserService userService;

    @Autowired
    private AccountService accountService;

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest().body("User not found");
        }

        Map<String, Object> response = new HashMap<>();
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());
        response.put("phone", user.getPhone());
        response.put("address", user.getAddress());
        response.put("city", user.getCity());
        response.put("state", user.getState());
        response.put("zipCode", user.getZipCode());

        if (user.getDateOfBirth() != null) {
            response.put("dateOfBirth", user.getDateOfBirth().toString());
        }

        Account account = accountService.getAccountByUser(user);
        if (account != null) {
            response.put("accountNumber", account.getAccountNumber());
            response.put("accountType", account.getAccountType());
        }

        return ResponseEntity.ok(response);
    }

    @PutMapping("/update-contact")
    public ResponseEntity<?> updateContact(@RequestBody Map<String, Object> request, Authentication authentication) {
        String username = authentication.getName();

        String email = (String) request.get("email");
        String phone = (String) request.get("phone");
        String address = (String) request.get("address");
        String city = (String) request.get("city");
        String state = (String) request.get("state");
        String zipCode = (String) request.get("zipCode");

        User user = userService.updateContactDetails(username, email, phone, address, city, state, zipCode);

        Map<String, Object> response = new HashMap<>();
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());
        response.put("phone", user.getPhone());
        response.put("address", user.getAddress());
        response.put("city", user.getCity());
        response.put("state", user.getState());
        response.put("zipCode", user.getZipCode());

        return ResponseEntity.ok(response);
    }
}
