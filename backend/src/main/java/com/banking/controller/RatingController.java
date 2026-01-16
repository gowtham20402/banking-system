package com.banking.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.banking.entity.Rating;
import com.banking.entity.User;
import com.banking.service.RatingService;
import com.banking.service.UserService;

@RestController
@RequestMapping("/api/customer")
@CrossOrigin(origins = "http://localhost:4200")
public class RatingController {

    @Autowired
    private UserService userService;

    @Autowired
    private RatingService ratingService;

    @PostMapping("/rate")
    public ResponseEntity<?> rate(@RequestBody Map<String, Object> request, Authentication authentication) {
        Integer ratingValue = null;
        Object ratingObj = request.get("rating");
        if (ratingObj instanceof Integer) {
            ratingValue = (Integer) ratingObj;
        } else if (ratingObj instanceof Number) {
            ratingValue = ((Number) ratingObj).intValue();
        }

        if (ratingValue == null || ratingValue < 1 || ratingValue > 5) {
            return ResponseEntity.badRequest().body("Invalid rating");
        }

        String review = (String) request.get("review");

        String username = authentication.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest().body("User not found");
        }

        Rating rating = ratingService.createOrUpdateRating(user, ratingValue, review);

        Map<String, Object> response = new HashMap<>();
        response.put("id", rating.getId());
        response.put("username", user.getUsername());
        response.put("rating", rating.getRating());
        response.put("review", rating.getReview());
        response.put("createdAt", String.valueOf(rating.getCreatedAt()));

        return ResponseEntity.ok(response);
    }
}
