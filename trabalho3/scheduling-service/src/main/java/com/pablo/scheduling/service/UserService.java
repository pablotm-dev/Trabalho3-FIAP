package com.pablo.scheduling.service;

import com.pablo.scheduling.model.User;
import com.pablo.scheduling.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing users
 */
@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Find a user by ID
     * @param id the ID of the user to find
     * @return an Optional containing the user if found
     */
    @Transactional(readOnly = true)
    public Optional<User> findById(UUID id) {
        return userRepository.findById(id);
    }

    /**
     * Find a user by username
     * @param username the username of the user to find
     * @return an Optional containing the user if found
     */
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Find a user by email
     * @param email the email of the user to find
     * @return an Optional containing the user if found
     */
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Get all users
     * @return a list of all users
     */
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    /**
     * Save a user
     * @param user the user to save
     * @return the saved user
     */
    @Transactional
    public User save(User user) {
        return userRepository.save(user);
    }

    /**
     * Delete a user by ID
     * @param id the ID of the user to delete
     */
    @Transactional
    public void deleteById(UUID id) {
        userRepository.deleteById(id);
    }

    /**
     * Check if a user exists with the given username
     * @param username the username to check
     * @return true if a user exists with the given username, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * Check if a user exists with the given email
     * @param email the email to check
     * @return true if a user exists with the given email, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Load a user by username for Spring Security
     * @param username the username to load
     * @return the UserDetails for the user
     * @throws UsernameNotFoundException if the user is not found
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }
}