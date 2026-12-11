
package com.approvalflow.service;

import com.approvalflow.entity.User;
import com.approvalflow.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found: " + email));
    }

    public boolean userExists(String email) {
        return userRepository.existsByEmail(email);
    }
}
