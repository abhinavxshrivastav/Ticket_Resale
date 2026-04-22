package com.example.ticketresale.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.ticketresale.model.User;
import com.example.ticketresale.repository.UserRepository;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * LOGIN: phone + role
     * - If phone exists → return that user (ignore role, use stored role)
     * - If phone new   → create user with chosen role
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String phone = body.get("phoneNumber");
        String role  = body.get("role");

        if (phone == null || phone.isBlank())
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Phone number is required");

        User existing = userRepository.findByPhoneNumber(phone);
        if (existing != null)
            return ResponseEntity.ok(existing);

        // New user — validate role
        if (role == null || role.isBlank()) role = "BUYER";
        String r = role.toUpperCase();
        if (!r.equals("BUYER") && !r.equals("SELLER") && !r.equals("ADMIN"))
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid role: " + role);

        User newUser = new User();
        newUser.setPhoneNumber(phone);
        newUser.setRole(r);
        newUser.setVerified(false);
        return ResponseEntity.status(HttpStatus.CREATED).body(userRepository.save(newUser));
    }

    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody User user) {
        if (user.getPhoneNumber() == null || user.getPhoneNumber().isBlank())
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Phone number is required");
        String r = user.getRole() == null ? "" : user.getRole().toUpperCase();
        if (!r.equals("SELLER") && !r.equals("ADMIN") && !r.equals("BUYER"))
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Role must be SELLER, BUYER, or ADMIN");
        if (userRepository.findByPhoneNumber(user.getPhoneNumber()) != null)
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Phone number already registered");
        return ResponseEntity.status(HttpStatus.CREATED).body(userRepository.save(user));
    }

    @GetMapping
    public List<User> getAllUsers() { return userRepository.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        return userRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found: " + id));
    }
}
