package com.trainingproject.issuetracksys.service;

import com.trainingproject.issuetracksys.model.User;
import com.trainingproject.issuetracksys.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User registerUser(String username, String email, String password, String fullName) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        User user = User.builder()
                .username(username)
                .email(email)
                .password(password) // In a real app, hash this!
                .fullName(fullName)
                .build();

        return userRepository.save(user);
    }

    public Optional<User> authenticate(String username, String password) {
        // Hardcoded Admin Logic
        if ("admin".equals(username) && "admin".equals(password)) {
            return Optional.of(User.builder()
                    .username("admin")
                    .fullName("Campus Admin")
                    .role("ADMIN")
                    .build());
        }

        return userRepository.findByUsername(username)
                .filter(user -> user.getPassword().equals(password));
    }

    public java.util.List<User> getWorkers() {
        return userRepository.findByRole("WORKER");
    }

    public User saveWorker(User worker) {
        worker.setRole("WORKER");
        return userRepository.save(worker);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
