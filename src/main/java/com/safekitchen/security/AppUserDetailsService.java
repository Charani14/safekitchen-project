package com.safekitchen.security;

import com.safekitchen.model.User;
import com.safekitchen.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// Loads a user from database for login check (email + BCrypt password)
@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    // Spring gives us the repository
    public AppUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // find our User entity by email
        User u = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        // convert to Spring's UserDetails (role becomes ROLE_<ROLE>)
        return org.springframework.security.core.userdetails.User
                .withUsername(u.getEmail())
                .password(u.getPassword())
                .roles(u.getRole().name())
                .build();
    }
}
