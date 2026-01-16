package com.banking.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.banking.entity.User;
import com.banking.service.AccountService;
import com.banking.service.UserService;

@RestController
@RequestMapping("/api/customer")
@CrossOrigin(origins = "http://localhost:4200")
public class JointHoldersController {

    @Autowired
    private UserService userService;

    @Autowired
    private AccountService accountService;

    @GetMapping("/joint-holders")
    public ResponseEntity<?> getJointHolders(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest().body("User not found");
        }

        List<User> jointHolders = accountService.getJointHolders(user);
        List<Map<String, Object>> responseList = new ArrayList<>();

        for (User jh : jointHolders) {
            Map<String, Object> item = new HashMap<>();
            item.put("username", jh.getUsername());
            item.put("email", jh.getEmail());
            item.put("phone", jh.getPhone());
            item.put("address", jh.getAddress());
            item.put("city", jh.getCity());
            item.put("state", jh.getState());
            item.put("zipCode", jh.getZipCode());
            if (jh.getDateOfBirth() != null) {
                item.put("dateOfBirth", jh.getDateOfBirth().toString());
            }
            responseList.add(item);
        }

        return ResponseEntity.ok(responseList);
    }
}
