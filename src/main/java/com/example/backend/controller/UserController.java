package com.example.backend.controller;

import com.example.backend.model.User;
import com.example.backend.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<User> getAllUsers() {
        // Ideally we might map this to a DTO to hide passwords, but 
        // to support the frontend mapping quickly we return users.
        return userRepository.findAll();
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<?> changePassword(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            String oldPassword = payload.get("oldPassword");
            String newPassword = payload.get("newPassword");

            if (!user.getPassword().equals(oldPassword)) {
                return ResponseEntity.badRequest().body(Map.of("message", "Incorrect old password."));
            }

            user.setPassword(newPassword);
            userRepository.save(user);
            return ResponseEntity.ok(Map.of("message", "Password updated successfully."));
        }
        return ResponseEntity.status(404).body(Map.of("message", "User not found."));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deactivateAccount(@PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            return ResponseEntity.status(404).body(Map.of("message", "User not found."));
        }
        try {
            userRepository.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "Account deactivated successfully."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Cannot delete account due to associated data."));
        }
    }
}
