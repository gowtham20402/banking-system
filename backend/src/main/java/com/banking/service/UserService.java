package com.banking.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.banking.dto.JointHolderRequest;
import com.banking.entity.Account;
import com.banking.entity.User;
import com.banking.repository.UserRepository;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AccountService accountService;

    public User registerCustomer(String username, String password, String email) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setRole("CUSTOMER");
        return userRepository.save(user);
    }

    @Transactional
    public User registerCustomerWithDetails(String username, String password, String email,
                                             String phone, String address, String city,
                                             String state, String zipCode, String dateOfBirth,
                                             String accountType, List<JointHolderRequest> jointHolders) {
        // Validate and create primary user
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        User primaryUser = new User();
        primaryUser.setUsername(username);
        primaryUser.setPassword(passwordEncoder.encode(password));
        primaryUser.setEmail(email);
        primaryUser.setPhone(phone);
        primaryUser.setAddress(address);
        primaryUser.setCity(city);
        primaryUser.setState(state);
        primaryUser.setZipCode(zipCode);
        if (dateOfBirth != null && !dateOfBirth.isEmpty()) {
            primaryUser.setDateOfBirth(LocalDate.parse(dateOfBirth));
        }
        primaryUser.setRole("CUSTOMER");
        primaryUser = userRepository.save(primaryUser);

        // Create account
        Account account = accountService.createAccount(accountType);
        
        // Add primary user as account holder
        accountService.addAccountHolder(account, primaryUser, true);
        if ("JOINT".equals(accountType) && jointHolders != null && !jointHolders.isEmpty()) {

            if (jointHolders.size() > 2) {
                throw new RuntimeException("Maximum 2 joint holders allowed");
            }
        
            for (JointHolderRequest jointHolder : jointHolders) {
        
                String jhUsername = jointHolder.getUsername();
                String jhPassword = jointHolder.getPassword();
                String jhEmail = jointHolder.getEmail();
        
                if (userRepository.existsByUsername(jhUsername)) {
                    throw new RuntimeException("Joint holder username already exists: " + jhUsername);
                }
                if (userRepository.existsByEmail(jhEmail)) {
                    throw new RuntimeException("Joint holder email already exists: " + jhEmail);
                }
        
                User jointUser = new User();
                jointUser.setUsername(jhUsername);
                jointUser.setPassword(passwordEncoder.encode(jhPassword));
                jointUser.setEmail(jhEmail);
                jointUser.setPhone(jointHolder.getPhone());
                jointUser.setAddress(jointHolder.getAddress());
                jointUser.setCity(jointHolder.getCity());
                jointUser.setState(jointHolder.getState());
                jointUser.setZipCode(jointHolder.getZipCode());
        
                if (jointHolder.getDateOfBirth() != null &&
                    !jointHolder.getDateOfBirth().isEmpty()) {
                    jointUser.setDateOfBirth(
                        LocalDate.parse(jointHolder.getDateOfBirth())
                    );
                }
        
                jointUser.setRole("CUSTOMER");
                jointUser = userRepository.save(jointUser);
        
                accountService.addAccountHolder(account, jointUser, false);
            }
        }
        

        return primaryUser;
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public User updateContactDetails(String username, String email, String phone, 
                                     String address, String city, String state, String zipCode) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if email is being changed and if it already exists for another user
        if (email != null && !email.equals(user.getEmail())) {
            Optional<User> existingUser = userRepository.findByEmail(email);
            if (existingUser.isPresent() && !existingUser.get().getId().equals(user.getId())) {
                throw new RuntimeException("Email already exists");
            }
        }

        if (email != null) {
            user.setEmail(email);
        }
        if (phone != null) {
            user.setPhone(phone);
        }
        if (address != null) {
            user.setAddress(address);
        }
        if (city != null) {
            user.setCity(city);
        }
        if (state != null) {
            user.setState(state);
        }
        if (zipCode != null) {
            user.setZipCode(zipCode);
        }

        return userRepository.save(user);
    }

    public List<User> getAllCustomers() {
        List<User> allUsers = userRepository.findAll();
        List<User> customers = new java.util.ArrayList<>();

        for (User user : allUsers) {
            if ("CUSTOMER".equals(user.getRole())) {
                customers.add(user);
            }
        }

        return customers;
    }
}

